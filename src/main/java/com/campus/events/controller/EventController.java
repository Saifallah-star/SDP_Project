package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.EventRegistrationFacade;
import com.campus.events.model.Observer;
import com.campus.events.model.OpenRegistrationPolicy;
import com.campus.events.model.RegistrationPolicy;
import com.campus.events.model.StaffOnlyPolicy;
import com.campus.events.view.IEventView;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EventController {
    private final IEventView view;
    private final EventRegistrationFacade facade;
    private final List<Event> events = new ArrayList<>();
    private final List<Observer> observers = new ArrayList<>();
    private int nextEventNumber = 1;

    public EventController(IEventView view, EventRegistrationFacade facade) {
        this.view = view;
        this.facade = facade;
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

        event.notifyObservers("Event created (capacity: " + capacity + ", waitlist: " + waitlistAllowed + ")");
        refreshEvents();
        view.showMessage("Created event: " + event.getTitle());
        return event;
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
