package com.campus.events.controller;

import com.campus.events.model.entity.Event;
import com.campus.events.model.facade.EventRegistrationFacade;
import com.campus.events.model.repository.CampusDataRepository;
import com.campus.events.model.repository.CsvCampusDataStore;
import com.campus.events.model.strategy.OpenRegistrationPolicy;
import com.campus.events.model.strategy.RegistrationPolicy;
import com.campus.events.model.strategy.StaffOnlyPolicy;
import com.campus.events.model.observer.Observer;
import com.campus.events.view.IEventView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EventController {
    private final IEventView view;
    private final EventRegistrationFacade facade;
    private final CampusDataRepository repository;
    private final List<Event> events = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();
    private int nextEventNumber = 1;

    public EventController(IEventView view, EventRegistrationFacade facade) {
        this(view, facade, new CsvCampusDataStore());
    }

    public EventController(IEventView view, EventRegistrationFacade facade, CampusDataRepository repository) {
        this.view = view;
        this.facade = facade;
        this.repository = repository;
        loadStoredEvents();
    }

    private void loadStoredEvents() {
        if (repository == null) {
            return;
        }
        try {
            events.addAll(repository.loadEvents());
            List<String> ids = new ArrayList<>(events.size());
            for (Event event : events) {
                ids.add(event.getId());
            }
            nextEventNumber = CampusDataRepository.nextSequenceNumber(ids);
        } catch (RuntimeException ex) {
            view.showError("Could not load saved events: " + ex.getMessage());
        }
    }

    public void attachObserver(Observer observer) {
        if (observer == null || observers.contains(observer)) {
            return;
        }
        observers.add(observer);
        for (Event event : events) {
            event.registerObserver(observer);
        }
    }

    public Event handleCreateEvent(String title, LocalDate date, int capacity, boolean waitlistAllowed) {
        if (title == null || title.isBlank()) {
            view.showError("Event title cannot be empty.");
            return null;
        }
        if (date == null) {
            view.showError("Please choose an event date.");
            return null;
        }
        if (capacity <= 0) {
            view.showError("Capacity must be at least 1.");
            return null;
        }

        String id = String.format("EV-%03d", nextEventNumber++);
        Event event = new Event(id, title.trim(), date, capacity, waitlistAllowed);
        for (Observer observer : observers) {
            event.registerObserver(observer);
        }
        events.add(event);
        boolean saved = saveEvents();

        event.notifyObservers("Event created (capacity: " + capacity + ", waitlist: " + waitlistAllowed + ")");
        refreshEvents();
        if (saved) {
            view.showMessage("Created event: " + event.getTitle());
        }
        return event;
    }

    public boolean saveEvents() {
        if (repository == null) {
            return true;
        }
        try {
            repository.saveEvents(events);
            return true;
        } catch (RuntimeException ex) {
            view.showError("Could not save events: " + ex.getMessage());
            return false;
        }
    }

    public void handlePolicyChange(String policyName) {
        RegistrationPolicy policy = "Staff Priority Only".equals(policyName)
                ? new StaffOnlyPolicy()
                : new OpenRegistrationPolicy();

        facade.setPolicy(policy);
        view.showMessage("Active policy: " + policy.getName());
    }

    public List<Event> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public void refreshEvents() {
        view.showEvents(new ArrayList<>(events));
    }
}
