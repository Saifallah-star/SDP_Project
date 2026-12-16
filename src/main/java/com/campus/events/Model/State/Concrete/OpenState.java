package com.campus.events.Model.State.Concrete;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Model.State.Interface.EventState;

public class OpenState implements EventState {
    @Override
    public boolean register(Event e, Participant p) {
        if (e == null || p == null) {
            return false;
        }
        if (e.isRegistered(p)) {
            return false;
        }
        if (e.getAvailableSeats() <= 0) {
            e.setState(new FullState());
            return e.getState().register(e, p);
        }

        e.addRegisteredParticipant(p);
        if (e.getAvailableSeats() == 0) {
            e.setState(new FullState());
        }
        return true;
    }

    @Override
    public boolean cancel(Event e, Participant p) {
        if (e == null || p == null) {
            return false;
        }
        if (!e.isRegistered(p)) {
            return false;
        }
        return e.removeRegisteredParticipant(p);
    }
}
