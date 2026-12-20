package com.campus.events.model.observer;

import com.campus.events.model.entity.Event;

import java.util.List;

/**
 * Shared concrete observer capturing participant-facing event notices across all events.
 */
public final class ParticipantNotice extends AbstractObserverLog {
    private static final ParticipantNotice INSTANCE = new ParticipantNotice();

    private ParticipantNotice() {
        super("[ParticipantNotice]");
    }

    public static ParticipantNotice getInstance() {
        return INSTANCE;
    }

    @Override
    protected String formatEntry(Event event, String message) {
        return formatNotice(event, message);
    }

    public static String formatNotice(Event event, String message) {
        return event.getTitle() + " [" + event.getId() + "] - " + message;
    }

    public List<String> getNotices() {
        return getRecords();
    }
}
