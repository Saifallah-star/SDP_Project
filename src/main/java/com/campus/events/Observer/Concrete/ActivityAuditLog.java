package com.campus.events.Observer.Concrete;

import com.campus.events.Model.Entity.Event;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Shared concrete observer maintaining a timestamped audit trail across all events.
 */
public final class ActivityAuditLog extends AbstractObserverLog {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final ActivityAuditLog INSTANCE = new ActivityAuditLog();

    private ActivityAuditLog() {
        super("[ActivityAuditLog]");
    }

    public static ActivityAuditLog getInstance() {
        return INSTANCE;
    }

    @Override
    protected String formatEntry(Event event, String message) {
        String time = LocalTime.now().format(TIME_FMT);
        return String.format("[%s] %s [%s] | %s (seats: %d/%d, waitlist: %d)",
                time,
                event.getTitle(),
                event.getId(),
                message,
                event.getAvailableSeats(),
                event.getCapacity(),
                event.getWaitlist().size());
    }

    public List<String> getEntries() {
        return getRecords();
    }
}
