package com.campus.events.model.repository;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.state.ClosedState;
import com.campus.events.model.state.FullState;
import com.campus.events.model.state.OpenState;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Normalized 3-file CSV persistence store (events.csv, participants.csv, registrations.csv).
 */
public class CsvCampusDataStore implements CampusDataRepository {
    private static final String EVENTS_FILE = "events.csv";
    private static final String PARTICIPANTS_FILE = "participants.csv";
    private static final String REGISTRATIONS_FILE = "registrations.csv";

    private static final String EVENTS_HEADER = "id,title,date,capacity,waitlistAllowed,status";
    private static final String PARTICIPANTS_HEADER = "id,name,role";
    private static final String REGISTRATIONS_HEADER = "eventId,participantId,status,position";

    private static final String STATUS_REGISTERED = "REGISTERED";
    private static final String STATUS_WAITLISTED = "WAITLISTED";

    private final Path dataDir;

    public CsvCampusDataStore() {
        this(Path.of("data"));
    }

    public CsvCampusDataStore(Path dataDir) {
        this.dataDir = Objects.requireNonNull(dataDir, "Data directory cannot be null");
    }

    @Override
    public List<Participant> loadParticipants() {
        ensureSeeded();
        List<Participant> result = new ArrayList<>();
        for (List<String> cols : readCsvRows(dataDir.resolve(PARTICIPANTS_FILE))) {
            if (cols.size() < 3) {
                continue;
            }
            result.add(new Participant(cols.get(0), cols.get(1), cols.get(2)));
        }
        return result;
    }

    @Override
    public List<Event> loadEvents() {
        return loadEvents(loadParticipants());
    }

    @Override
    public List<Event> loadEvents(List<Participant> participants) {
        ensureSeeded();
        Map<String, Participant> byId = new HashMap<>();
        if (participants != null) {
            for (Participant p : participants) {
                byId.put(p.getId(), p);
            }
        }

        Map<String, List<RegistrationRow>> registrationsByEvent = loadRegistrationRows();
        List<Event> events = new ArrayList<>();

        for (List<String> cols : readCsvRows(dataDir.resolve(EVENTS_FILE))) {
            if (cols.size() < 6) {
                continue;
            }
            String id = cols.get(0);
            String title = cols.get(1);
            LocalDate date = LocalDate.parse(cols.get(2));
            int capacity = Integer.parseInt(cols.get(3));
            boolean waitlistAllowed = Boolean.parseBoolean(cols.get(4));
            String status = cols.get(5);

            Event event = new Event(id, title, date, capacity, waitlistAllowed);
            hydrateRegistrations(event, registrationsByEvent.getOrDefault(id, List.of()), byId, status);
            events.add(event);
        }
        return events;
    }

    @Override
    public void saveParticipants(List<Participant> participants) {
        ensureDirectory();
        List<String> lines = new ArrayList<>();
        lines.add(PARTICIPANTS_HEADER);
        if (participants != null) {
            for (Participant p : participants) {
                lines.add(toCsvLine(p.getId(), p.getName(), p.getRole()));
            }
        }
        writeLinesAtomically(dataDir.resolve(PARTICIPANTS_FILE), lines);
    }

    @Override
    public void saveEvents(List<Event> events) {
        ensureDirectory();
        List<String> eventLines = new ArrayList<>();
        eventLines.add(EVENTS_HEADER);
        List<String> registrationLines = new ArrayList<>();
        registrationLines.add(REGISTRATIONS_HEADER);

        if (events != null) {
            for (Event event : events) {
                eventLines.add(toCsvLine(
                        event.getId(),
                        event.getTitle(),
                        event.getDate().toString(),
                        String.valueOf(event.getCapacity()),
                        String.valueOf(event.isWaitlistAllowed()),
                        event.getStatus()));

                int regPos = 1;
                for (Participant p : event.getRegisteredParticipants()) {
                    registrationLines.add(toCsvLine(event.getId(), p.getId(), STATUS_REGISTERED, String.valueOf(regPos++)));
                }
                int waitPos = 1;
                for (Participant p : event.getWaitlist()) {
                    registrationLines.add(toCsvLine(event.getId(), p.getId(), STATUS_WAITLISTED, String.valueOf(waitPos++)));
                }
            }
        }
        writeLinesAtomically(dataDir.resolve(EVENTS_FILE), eventLines);
        writeLinesAtomically(dataDir.resolve(REGISTRATIONS_FILE), registrationLines);
    }

    private void hydrateRegistrations(
            Event event,
            List<RegistrationRow> rows,
            Map<String, Participant> byId,
            String persistedStatus) {
        List<RegistrationRow> registeredRows = new ArrayList<>();
        List<RegistrationRow> waitlistedRows = new ArrayList<>();
        for (RegistrationRow row : rows) {
            if (STATUS_REGISTERED.equalsIgnoreCase(row.status())) {
                registeredRows.add(row);
            } else if (STATUS_WAITLISTED.equalsIgnoreCase(row.status())) {
                waitlistedRows.add(row);
            }
        }
        registeredRows.sort(Comparator.comparingInt(RegistrationRow::position));
        waitlistedRows.sort(Comparator.comparingInt(RegistrationRow::position));

        for (RegistrationRow row : registeredRows) {
            Participant participant = byId.get(row.participantId());
            if (participant == null || event.isRegistered(participant) || event.isWaitlisted(participant)) {
                continue;
            }
            if (event.getAvailableSeats() > 0) {
                event.addRegisteredParticipant(participant);
            } else {
                event.addToWaitlist(participant);
            }
        }

        boolean isClosed = "Closed".equalsIgnoreCase(persistedStatus);
        for (RegistrationRow row : waitlistedRows) {
            Participant participant = byId.get(row.participantId());
            if (participant == null || event.isRegistered(participant) || event.isWaitlisted(participant)) {
                continue;
            }
            if (!isClosed && event.getAvailableSeats() > 0) {
                event.addRegisteredParticipant(participant);
            } else {
                event.addToWaitlist(participant);
            }
        }

        if (isClosed) {
            event.setState(new ClosedState());
        } else if (event.getAvailableSeats() <= 0) {
            event.setState(new FullState());
        } else {
            event.setState(new OpenState());
        }
    }

    private Map<String, List<RegistrationRow>> loadRegistrationRows() {
        Map<String, List<RegistrationRow>> grouped = new HashMap<>();
        for (List<String> cols : readCsvRows(dataDir.resolve(REGISTRATIONS_FILE))) {
            if (cols.size() < 4) {
                continue;
            }
            String eventId = cols.get(0);
            String participantId = cols.get(1);
            String status = cols.get(2);
            int position = Integer.parseInt(cols.get(3));
            grouped.computeIfAbsent(eventId, k -> new ArrayList<>())
                    .add(new RegistrationRow(participantId, status, position));
        }
        return grouped;
    }

    private void ensureSeeded() {
        ensureDirectory();
        Path eventsFile = dataDir.resolve(EVENTS_FILE);
        Path participantsFile = dataDir.resolve(PARTICIPANTS_FILE);
        Path registrationsFile = dataDir.resolve(REGISTRATIONS_FILE);

        if (!Files.exists(participantsFile)) {
            writeLinesAtomically(participantsFile, List.of(
                    PARTICIPANTS_HEADER,
                    "P-001,Salma Mostafa,Student",
                    "P-002,Dr. Hany Mansour,Staff",
                    "P-003,Youssef Ibrahim,Student",
                    "P-004,Mona El-Sayed,Staff"));
        }
        if (!Files.exists(eventsFile)) {
            writeLinesAtomically(eventsFile, List.of(
                    EVENTS_HEADER,
                    "EV-001,Campus AI Hackathon,2026-12-22,2,true,Full",
                    "EV-002,Software Architecture Talk,2026-12-26,3,true,Open",
                    "EV-003,Faculty Research Roundtable,2026-12-30,2,false,Open"));
        }
        if (!Files.exists(registrationsFile)) {
            writeLinesAtomically(registrationsFile, List.of(
                    REGISTRATIONS_HEADER,
                    "EV-001,P-001,REGISTERED,1",
                    "EV-001,P-002,REGISTERED,2",
                    "EV-001,P-003,WAITLISTED,1",
                    "EV-002,P-004,REGISTERED,1"));
        }
    }

    private void ensureDirectory() {
        try {
            Files.createDirectories(dataDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create CSV directory: " + dataDir, e);
        }
    }

    private void writeLinesAtomically(Path file, List<String> lines) {
        Path tmpFile = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.write(tmpFile, lines, StandardCharsets.UTF_8);
            try {
                Files.move(tmpFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmpFile, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write CSV file: " + file, e);
        }
    }

    private List<List<String>> readCsvRows(Path file) {
        try {
            String content = Files.readString(file, StandardCharsets.UTF_8);
            List<List<String>> records = parseCsvRecords(content);
            if (records.size() <= 1) {
                return List.of();
            }
            return records.subList(1, records.size());
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read CSV file: " + file, e);
        }
    }

    private static String toCsvLine(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(fields[i]));
        }
        return sb.toString();
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        boolean needsQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needsQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }

    private static List<List<String>> parseCsvRecords(String content) {
        List<List<String>> records = new ArrayList<>();
        List<String> currentRecord = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < content.length(); i++) {
            char ch = content.charAt(i);
            if (inQuotes) {
                if (ch == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        inQuotes = false;
                    }
                } else {
                    field.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                currentRecord.add(field.toString());
                field.setLength(0);
            } else if (ch == '\r' || ch == '\n') {
                if (ch == '\r' && i + 1 < content.length() && content.charAt(i + 1) == '\n') {
                    i++;
                }
                currentRecord.add(field.toString());
                field.setLength(0);
                if (!(currentRecord.size() == 1 && currentRecord.get(0).isEmpty())) {
                    records.add(currentRecord);
                }
                currentRecord = new ArrayList<>();
            } else {
                field.append(ch);
            }
        }

        if (inQuotes) {
            throw new IllegalArgumentException("Malformed CSV: unclosed quoted field");
        }
        if (field.length() > 0 || !currentRecord.isEmpty()) {
            currentRecord.add(field.toString());
            records.add(currentRecord);
        }
        return records;
    }

    private record RegistrationRow(String participantId, String status, int position) {
    }
}
