package com.campus.events.controller;

import com.campus.events.model.CancelCommand;
import com.campus.events.model.CommandInvoker;
import com.campus.events.model.Event;
import com.campus.events.model.EventRegistrationFacade;
import com.campus.events.model.Participant;
import com.campus.events.model.RegisterCommand;
import com.campus.events.view.IRegistrationView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class RegistrationController {
    private final IRegistrationView view;
    private final EventController eventController;
    private final CommandInvoker invoker;
    private final EventRegistrationFacade facade;
    private final List<Participant> participants = new ArrayList<>();
    private Event selectedEvent;
    private int nextParticipantNumber = 1;

    public RegistrationController(
            IRegistrationView view,
            EventController eventController,
            CommandInvoker invoker,
            EventRegistrationFacade facade) {
        this.view = view;
        this.eventController = eventController;
        this.invoker = invoker;
        this.facade = facade;
    }

    public Participant handleAddParticipant(String name, String role) {
        if (name == null || name.isBlank()) {
            view.showError("Participant name cannot be empty.");
            return null;
        }
        if (role == null || role.isBlank()) {
            view.showError("Select a participant role.");
            return null;
        }

        String id = String.format("P-%03d", nextParticipantNumber++);
        Participant participant = new Participant(id, name.trim(), role);
        participants.add(participant);
        view.showParticipants(new ArrayList<>(participants));
        view.showMessage("Added participant: " + participant.getName());
        return participant;
    }

    public void handleRegister(Participant participant, Event event) {
        RegisterCommand command = new RegisterCommand(facade, participant, event);
        invoker.setCommand(command);
        invoker.trigger();

        selectedEvent = event;
        syncAfterChange();

        if (command.isSucceeded()) {
            view.showMessage(facade.getLastMessage());
        } else {
            view.showError(facade.getLastMessage());
        }
    }

    public void handleCancel(Participant participant, Event event) {
        CancelCommand command = new CancelCommand(facade, participant, event);
        invoker.setCommand(command);
        invoker.trigger();

        selectedEvent = event;
        syncAfterChange();

        if (command.isSucceeded()) {
            view.showMessage(facade.getLastMessage());
        } else {
            view.showError(facade.getLastMessage());
        }
    }

    public void handleSelectEvent(Event event) {
        selectedEvent = event;
        if (event == null) {
            view.showWaitlist(new LinkedList<>());
        } else {
            view.showWaitlist(new LinkedList<>(event.getWaitlist()));
        }
    }

    public List<Participant> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    private void syncAfterChange() {
        eventController.refreshEvents();
        view.showParticipants(new ArrayList<>(participants));
        handleSelectEvent(selectedEvent);
    }
}
