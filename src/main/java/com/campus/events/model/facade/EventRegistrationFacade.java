package com.campus.events.model.facade;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.state.ClosedState;
import com.campus.events.model.state.FullState;
import com.campus.events.model.state.OpenState;
import com.campus.events.model.strategy.OpenRegistrationPolicy;
import com.campus.events.model.strategy.RegistrationPolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class EventRegistrationFacade {
    private RegistrationPolicy policy;
    private String lastMessage;

    public EventRegistrationFacade() {
        this(new OpenRegistrationPolicy());
    }

    public EventRegistrationFacade(RegistrationPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "Registration policy cannot be null");
        this.lastMessage = "";
    }

    public RegistrationPolicy getPolicy() {
        return policy;
    }

    public void setPolicy(RegistrationPolicy policy) {
        this.policy = Objects.requireNonNull(policy, "Registration policy cannot be null");
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public boolean registerParticipant(Participant participant, Event event) {
        if (participant == null) {
            lastMessage = "Please select a participant.";
            return false;
        }
        if (event == null) {
            lastMessage = "Please select an event.";
            return false;
        }
        if (event.getState() instanceof ClosedState) {
            lastMessage = event.getTitle() + " is closed for registration.";
            return false;
        }
        if (event.isRegistered(participant)) {
            lastMessage = participant.getName() + " is already registered for " + event.getTitle() + ".";
            return false;
        }
        if (event.isWaitlisted(participant)) {
            lastMessage = participant.getName() + " is already on the waitlist for " + event.getTitle() + ".";
            return false;
        }
        if (!policy.isEligible(participant, event)) {
            lastMessage = participant.getName() + " (" + participant.getRole()
                    + ") is not eligible under policy: " + policy.getName() + ".";
            return false;
        }

        boolean wasFull = event.getState() instanceof FullState;
        boolean ok = event.register(participant);
        if (!ok) {
            lastMessage = event.getTitle() + " is full and waitlist is disabled.";
            return false;
        }

        if (event.isRegistered(participant)) {
            String suffix = (event.getState() instanceof FullState && !wasFull)
                    ? " (event is now Full)."
                    : ".";
            lastMessage = participant.getName() + " registered for " + event.getTitle() + suffix;
            return true;
        }
        if (event.isWaitlisted(participant)) {
            lastMessage = participant.getName() + " added to waitlist for " + event.getTitle() + ".";
            return true;
        }

        lastMessage = "Updated registration for " + participant.getName() + " on " + event.getTitle() + ".";
        return true;
    }

    public boolean cancelRegistration(Participant participant, Event event) {
        if (participant == null) {
            lastMessage = "Please select a participant.";
            return false;
        }
        if (event == null) {
            lastMessage = "Please select an event.";
            return false;
        }
        if (event.getState() instanceof ClosedState) {
            lastMessage = "Cannot cancel registration for closed event: " + event.getTitle() + ".";
            return false;
        }

        boolean wasRegistered = event.isRegistered(participant);
        boolean wasWaitlisted = event.isWaitlisted(participant);
        boolean wasFull = event.getState() instanceof FullState;
        List<Participant> beforeWaitlist = new ArrayList<>(event.getWaitlist());

        boolean ok = event.cancel(participant);
        if (!ok) {
            lastMessage = participant.getName() + " is not registered or waitlisted for " + event.getTitle() + ".";
            return false;
        }

        if (wasWaitlisted && !event.isWaitlisted(participant)) {
            lastMessage = participant.getName() + " removed from waitlist for " + event.getTitle() + ".";
        } else if (wasRegistered) {
            List<Participant> registeredNow = event.getRegisteredParticipants();
            List<String> promotedNames = new ArrayList<>();
            for (Participant candidate : beforeWaitlist) {
                if (registeredNow.contains(candidate)) {
                    promotedNames.add(candidate.getName());
                }
            }
            if (!promotedNames.isEmpty()) {
                lastMessage = "Cancelled registration for " + participant.getName()
                        + "; promoted from waitlist: " + String.join(", ", promotedNames) + ".";
            } else if (wasFull && event.getState() instanceof OpenState) {
                lastMessage = "Cancelled registration for " + participant.getName()
                        + " (seat opened: " + event.getAvailableSeats() + " available).";
            } else {
                lastMessage = "Cancelled registration for " + participant.getName() + ".";
            }
        } else {
            lastMessage = "Cancelled registration for " + participant.getName() + ".";
        }
        return true;
    }
}
