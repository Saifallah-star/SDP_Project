package com.campus.events.Model.State.Concrete;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Model.State.Interface.EventState;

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
