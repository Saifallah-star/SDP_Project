package com.campus.events.model.state;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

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
