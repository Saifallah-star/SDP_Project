package com.campus.events.Observer.Concrete;

import com.campus.events.Model.Entity.Event;

import java.util.List;

/**
 * Shared concrete observer tracking waitlist additions, removals, and seat promotions without mutating Event state.
 */
public final class WaitlistHandler extends AbstractObserverLog {
    private static final WaitlistHandler INSTANCE = new WaitlistHandler();

    private WaitlistHandler() {
        super("[WaitlistHandler]");
    }

    public static WaitlistHandler getInstance() {
        return INSTANCE;
    }

    @Override
    protected String formatEntry(Event event, String message) {
        if (!isWaitlistAction(message)) {
            return null;
        }
        return event.getTitle() + " [" + event.getId() + "] | " + message
                + " (waitlist size: " + event.getWaitlist().size() + ")";
    }

    private static boolean isWaitlistAction(String message) {
        return message.startsWith("Added to waitlist:")
                || message.startsWith("Removed from waitlist:")
                || message.contains("; promoted from waitlist:");
    }

    public List<String> getWaitlistEvents() {
        return getRecords();
    }
}
