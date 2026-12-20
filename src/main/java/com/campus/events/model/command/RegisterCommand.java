package com.campus.events.model.command;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.facade.EventRegistrationFacade;

public class RegisterCommand implements Command {
    private final EventRegistrationFacade facade;
    private final Participant participant;
    private final Event event;
    private boolean succeeded = false;


    @Override
    public void execute() {
        if (facade == null) {
            succeeded = false;
            return;
        }
        succeeded = facade.registerParticipant(participant, event);

    }

    public RegisterCommand(EventRegistrationFacade facade, Participant participant, Event event) {
        this.facade = facade;
        this.participant = participant;
        this.event = event;
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}
