package com.campus.events.model;

public class ClosedState implements EventState {
    @Override
    public boolean register(Event e, Participant p) {
        return false;
    }

    @Override
    public boolean cancel(Event e, Participant p) {
        return false;
    }
}
