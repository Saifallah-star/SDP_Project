package com.campus.events.controller;

import com.campus.events.model.command.CancelCommand;
import com.campus.events.model.command.Command;
import com.campus.events.model.command.CommandInvoker;
import com.campus.events.model.command.RegisterCommand;
import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import com.campus.events.model.facade.EventRegistrationFacade;
import com.campus.events.model.repository.CampusDataRepository;
import com.campus.events.model.repository.CsvCampusDataStore;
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
    private final CampusDataRepository repository;
    private final List<Participant> participants = new ArrayList<>();
    private Event selectedEvent;
    private int nextParticipantNumber = 1;

    public RegistrationController(
            IRegistrationView view,
            EventController eventController,
            CommandInvoker invoker,
            EventRegistrationFacade facade) {
        this(view, eventController, invoker, facade, new CsvCampusDataStore());
    }

    public RegistrationController(
            IRegistrationView view,
            EventController eventController,
            CommandInvoker invoker,
            EventRegistrationFacade facade,
            CampusDataRepository repository) {
        this.view = view;
        this.eventController = eventController;
        this.invoker = invoker;
        this.facade = facade;
        this.repository = repository;
        loadStoredParticipants();
    }

    private void loadStoredParticipants() {
        if (repository == null) {
            return;
        }
        try {
            participants.addAll(repository.loadParticipants());
            List<String> ids = new ArrayList<>(participants.size());
            for (Participant participant : participants) {
                ids.add(participant.getId());
            }
            nextParticipantNumber = CampusDataRepository.nextSequenceNumber(ids);
        } catch (RuntimeException ex) {
            view.showError("Could not load saved participants: " + ex.getMessage());
        }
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
        boolean saved = true;
        if (repository != null) {
            try {
                repository.saveParticipants(participants);
            } catch (RuntimeException ex) {
                saved = false;
                view.showError("Could not save participants: " + ex.getMessage());
            }
        }
        view.showParticipants(new ArrayList<>(participants));
        if (saved) {
            view.showMessage("Added participant: " + participant.getName());
        }
        return participant;
    }

    public void handleRegister(Participant participant, Event event) {
        RegisterCommand command = new RegisterCommand(facade, participant, event);
        executeRegistrationCommand(command, command::isSucceeded, event);
    }

    public void handleCancel(Participant participant, Event event) {
        CancelCommand command = new CancelCommand(facade, participant, event);
        executeRegistrationCommand(command, command::isSucceeded, event);
    }

    private void executeRegistrationCommand(
            Command command,
            java.util.function.BooleanSupplier succeededCheck,
            Event event) {
        invoker.setCommand(command);
        invoker.trigger();

        selectedEvent = event;
        boolean succeeded = succeededCheck.getAsBoolean();
        boolean saved = true;
        if (succeeded) {
            saved = eventController.saveEvents();
        }
        syncAfterChange();

        if (succeeded) {
            if (saved) {
                view.showMessage(facade.getLastMessage());
            }
        } else {
            view.showError(facade.getLastMessage());
        }
    }

    public void refreshParticipants() {
        view.showParticipants(new ArrayList<>(participants));
        handleSelectEvent(selectedEvent);
    }

    public void handleSelectEvent(Event event) {
        selectedEvent = event;
        view.selectEvent(event);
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
