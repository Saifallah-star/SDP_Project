package com.campus.events.Model.State.Concrete;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Model.State.Interface.EventState;

public class FullState implements EventState {
    @Override
    public boolean register(Event e, Participant p) {
        if (e == null || p == null) {
            return false;
        }
        if (e.isRegistered(p) || e.isWaitlisted(p)) {
            return false;
        }
        if (e.isWaitlistAllowed()) {
            return e.addToWaitlist(p);
        }
        return false;
    }

    @Override
    public boolean cancel(Event e, Participant p) {
        if (e == null || p == null) {
            return false;
        }
        if (e.isWaitlisted(p)) {
            return e.removeFromWaitlist(p);
        }
        if (e.isRegistered(p)) {
            e.removeRegisteredParticipant(p);
            if (e.hasWaitlistedParticipants()) {
                Participant next = e.pollNextWaitlisted();
                if (next != null) {
                    e.addRegisteredParticipant(next);
                }
            } else if (e.getAvailableSeats() > 0) {
                e.setState(new OpenState());
            }
            return true;
        }
        return false;
    }
}
