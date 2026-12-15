package com.campus.events.model;

public interface EventState {
    boolean register(Event e, Participant p);

    boolean cancel(Event e, Participant p);
}
