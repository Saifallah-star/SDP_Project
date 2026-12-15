package com.campus.events.model;

public class CancelCommand implements Command {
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
        succeeded = facade.cancelRegistration(participant, event);

    }

    public CancelCommand(EventRegistrationFacade facade, Participant participant, Event event) {
        this.facade = facade;
        this.participant = participant;
        this.event = event;
    }

    public boolean isSucceeded() {
        return succeeded;
    }
}
