package com.campus.events.model.state;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

public class OpenState implements EventState {
    @Override
    public boolean register(Event e, Participant p) {
        if (e == null || p == null) {
            return false;
        }
        if (e.isRegistered(p) || e.isWaitlisted(p)) {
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
        if (e.isWaitlisted(p)) {
            return e.removeFromWaitlist(p);
        }
        if (!e.isRegistered(p)) {
            return false;
        }
        return e.removeRegisteredParticipant(p);
    }
}
