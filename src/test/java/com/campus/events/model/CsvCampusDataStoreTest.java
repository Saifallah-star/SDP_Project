package com.campus.events.model;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.repository.CampusDataRepository;
import com.campus.events.model.repository.CsvCampusDataStore;
import com.campus.events.model.observer.ActivityAuditLog;
import com.campus.events.model.observer.ParticipantNotice;
import com.campus.events.model.observer.WaitlistHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public class CsvCampusDataStoreTest {
    public static void main(String[] args) throws IOException {
        testAutoSeedWhenDirectoryMissing();
        testRoundTripSaveAndSilentHydration();
        testMultilineCsvAndStateConsistency();
        testOverCapacityRegisteredRowsPreservedOnWaitlist();
        testNextSequenceNumberAndDefaultSeed();
        System.out.println("CsvCampusDataStoreTest passed.");
    }

    private static void testAutoSeedWhenDirectoryMissing() throws IOException {
        Path tempDir = Files.createTempDirectory("campus-csv-seed-");
        try {
            Path dataDir = tempDir.resolve("data");
            CampusDataRepository repo = new CsvCampusDataStore(dataDir);
            List<Participant> participants = repo.loadParticipants();
            List<Event> events = repo.loadEvents();

            ModelObserverTest.assertTrue(Files.exists(dataDir.resolve("events.csv")), "events.csv created");
            ModelObserverTest.assertTrue(Files.exists(dataDir.resolve("participants.csv")), "participants.csv created");
            ModelObserverTest.assertTrue(Files.exists(dataDir.resolve("registrations.csv")), "registrations.csv created");
            ModelObserverTest.assertTrue(!participants.isEmpty(), "Seeded participants loaded");
            ModelObserverTest.assertTrue(!events.isEmpty(), "Seeded events loaded");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void testRoundTripSaveAndSilentHydration() throws IOException {
        Path tempDir = Files.createTempDirectory("campus-csv-rt-");
        try {
            CsvCampusDataStore repo = new CsvCampusDataStore(tempDir);

            Participant p1 = new Participant("P-010", "Sara, Ali", "Student");
            Participant p2 = new Participant("P-011", "Dr. \"Tarek\" Adel", "Staff");
            Participant p3 = new Participant("P-012", "Laila Samir", "Student");
            Participant p4 = new Participant("P-013", "Ziad Nabil", "Student");

            Event fullEvent = new Event("EV-010", "Design, Patterns & More", LocalDate.of(2026, 12, 24), 1, true);
            fullEvent.register(p1);
            fullEvent.register(p2); // waitlisted #1
            fullEvent.register(p3); // waitlisted #2

            Event closedEvent = new Event("EV-011", "Archived Meetup", LocalDate.of(2026, 12, 28), 3, false);
            closedEvent.register(p4);
            closedEvent.closeEvent();

            repo.saveAll(List.of(fullEvent, closedEvent), List.of(p1, p2, p3, p4));

            ParticipantNotice.getInstance().clear();
            ActivityAuditLog.getInstance().clear();
            WaitlistHandler.getInstance().clear();

            List<Participant> loadedParticipants = repo.loadParticipants();
            List<Event> loadedEvents = repo.loadEvents();

            ModelObserverTest.assertEquals(4, loadedParticipants.size(), "4 participants loaded");
            ModelObserverTest.assertEquals("Sara, Ali", loadedParticipants.get(0).getName(), "Comma preserved");
            ModelObserverTest.assertEquals("Dr. \"Tarek\" Adel", loadedParticipants.get(1).getName(), "Quotes preserved");

            ModelObserverTest.assertEquals(2, loadedEvents.size(), "2 events loaded");
            Event reloadedFull = loadedEvents.get(0);
            ModelObserverTest.assertEquals("Design, Patterns & More", reloadedFull.getTitle(), "Event title comma preserved");
            ModelObserverTest.assertEquals("Full", reloadedFull.getStatus(), "Full status restored");
            ModelObserverTest.assertEquals(0, reloadedFull.getAvailableSeats(), "0 available seats");
            ModelObserverTest.assertEquals(1, reloadedFull.getRegisteredParticipants().size(), "1 registered");
            ModelObserverTest.assertEquals(2, reloadedFull.getWaitlist().size(), "2 waitlisted");
            ModelObserverTest.assertEquals("P-011", reloadedFull.getWaitlist().peek().getId(), "FIFO waitlist head preserved");

            Event reloadedClosed = loadedEvents.get(1);
            ModelObserverTest.assertEquals("Closed", reloadedClosed.getStatus(), "Closed status restored");
            ModelObserverTest.assertEquals(1, reloadedClosed.getRegisteredParticipants().size(), "Closed event keeps registered");

            ModelObserverTest.assertEquals(0, ParticipantNotice.getInstance().getNotices().size(),
                    "CSV hydration must not emit startup notices");
            ModelObserverTest.assertEquals(0, ActivityAuditLog.getInstance().getEntries().size(),
                    "CSV hydration must not emit startup audit entries");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void testMultilineCsvAndStateConsistency() throws IOException {
        Path tempDir = Files.createTempDirectory("campus-csv-ml-");
        try {
            CsvCampusDataStore repo = new CsvCampusDataStore(tempDir);
            Participant p1 = new Participant("P-020", "Nour\nEldin", "Student");
            Event e1 = new Event("EV-020", "Line1\nLine2 Event", LocalDate.of(2026, 12, 29), 2, true);
            repo.saveAll(List.of(e1), List.of(p1));

            // Overwrite events.csv with stale "Full" status despite 2 available seats
            Files.writeString(tempDir.resolve("events.csv"),
                    "id,title,date,capacity,waitlistAllowed,status\n"
                            + "EV-020,\"Line1\nLine2 Event\",2026-12-29,2,true,Full\n",
                    StandardCharsets.UTF_8);

            List<Participant> participants = repo.loadParticipants();
            List<Event> events = repo.loadEvents();
            ModelObserverTest.assertEquals("Nour\nEldin", participants.get(0).getName(), "Multiline name preserved");
            ModelObserverTest.assertEquals("Line1\nLine2 Event", events.get(0).getTitle(), "Multiline title preserved");
            ModelObserverTest.assertEquals("Open", events.get(0).getStatus(),
                    "Actual seat availability overrides stale Full status");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void testOverCapacityRegisteredRowsPreservedOnWaitlist() throws IOException {
        Path tempDir = Files.createTempDirectory("campus-csv-overcap-");
        try {
            Files.writeString(tempDir.resolve("participants.csv"),
                    "id,name,role\n"
                            + "P-101,Alice,Student\n"
                            + "P-102,Bob,Student\n"
                            + "P-103,Carol,Student\n"
                            + "P-104,Dave,Student\n",
                    StandardCharsets.UTF_8);
            Files.writeString(tempDir.resolve("events.csv"),
                    "id,title,date,capacity,waitlistAllowed,status\n"
                            + "EV-100,Small Seminar,2026-12-25,1,true,Full\n",
                    StandardCharsets.UTF_8);
            Files.writeString(tempDir.resolve("registrations.csv"),
                    "eventId,participantId,status,position\n"
                            + "EV-100,P-101,REGISTERED,1\n"
                            + "EV-100,P-102,REGISTERED,2\n"
                            + "EV-100,P-103,REGISTERED,3\n"
                            + "EV-100,P-104,WAITLISTED,1\n",
                    StandardCharsets.UTF_8);

            CsvCampusDataStore repo = new CsvCampusDataStore(tempDir);
            List<Event> events = repo.loadEvents();
            ModelObserverTest.assertEquals(1, events.size(), "1 over-capacity event loaded");
            Event loaded = events.get(0);
            ModelObserverTest.assertEquals("Full", loaded.getStatus(), "Over-capacity event is Full");
            ModelObserverTest.assertEquals(1, loaded.getRegisteredParticipants().size(), "Capacity limit respected for registered");
            ModelObserverTest.assertEquals("P-101", loaded.getRegisteredParticipants().get(0).getId(), "First registered kept");
            ModelObserverTest.assertEquals(3, loaded.getWaitlist().size(), "Overflow REGISTERED rows moved to waitlist");
            List<String> waitlistIds = loaded.getWaitlist().stream().map(Participant::getId).toList();
            ModelObserverTest.assertEquals(List.of("P-102", "P-103", "P-104"), waitlistIds,
                    "Overflow REGISTERED rows preserved ahead of WAITLISTED rows in order");
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private static void deleteRecursively(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return;
        }
        try (var stream = Files.walk(dir)) {
            stream.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        }
    }

    private static void testNextSequenceNumberAndDefaultSeed() {
        ModelObserverTest.assertEquals(1, CampusDataRepository.nextSequenceNumber(List.of()), "Empty starts at 1");
        ModelObserverTest.assertEquals(4, CampusDataRepository.nextSequenceNumber(List.of("EV-001", "EV-003")), "Next after EV-003");
        ModelObserverTest.assertEquals(5, CampusDataRepository.nextSequenceNumber(List.of("P-001", "P-004")), "Next after P-004");

        CsvCampusDataStore defaultStore = new CsvCampusDataStore();
        List<Participant> seededParticipants = defaultStore.loadParticipants();
        List<Event> seededEvents = defaultStore.loadEvents();
        ModelObserverTest.assertEquals(4, seededParticipants.size(), "Default data/participants.csv has 4 rows");
        ModelObserverTest.assertEquals(3, seededEvents.size(), "Default data/events.csv has 3 rows");
        ModelObserverTest.assertEquals("Full", seededEvents.get(0).getStatus(), "EV-001 seeded as Full");
        ModelObserverTest.assertEquals(1, seededEvents.get(0).getWaitlist().size(), "EV-001 has 1 waitlisted");
    }
}
