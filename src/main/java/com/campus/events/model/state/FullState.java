package com.campus.events.model.state;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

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
            while (e.getAvailableSeats() > 0 && e.hasWaitlistedParticipants()) {
                Participant next = e.pollNextWaitlisted();
                if (next != null) {
                    e.addRegisteredParticipant(next);
                }
            }
            if (e.getAvailableSeats() > 0) {
                e.setState(new OpenState());
            }
            return true;
        }
        return false;
    }
}
