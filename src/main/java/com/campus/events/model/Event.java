package com.campus.events.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class Event {
    private final String id;
    private final String title;
    private final LocalDate date;
    private final int capacity;
    private boolean waitlistAllowed;
    private EventState state;
    private final List<Participant> registeredParticipants = new ArrayList<>();
    private final Queue<Participant> waitlist = new LinkedList<>();

    public Event(String id, String title, LocalDate date, int capacity, boolean waitlistAllowed) {
        this.id = Objects.requireNonNull(id, "Event id cannot be null");
        this.title = Objects.requireNonNull(title, "Event title cannot be null");
        this.date = Objects.requireNonNull(date, "Event date cannot be null");
        this.capacity = Math.max(0, capacity);
        this.waitlistAllowed = waitlistAllowed;
        this.state = (this.capacity <= 0) ? new FullState() : new OpenState();
    }

    public boolean register(Participant p) {
        return state.register(this, p);
    }

    public boolean cancel(Participant p) {
        return state.cancel(this, p);
    }

    public EventState getState() {
        return state;
    }

    public void setState(EventState state) {
        this.state = Objects.requireNonNull(state, "Event state cannot be null");
    }

    public void closeEvent() {
        setState(new ClosedState());
    }

    public void openEvent() {
        if (getAvailableSeats() > 0) {
            setState(new OpenState());
        } else {
            setState(new FullState());
        }
    }

    public String getStatus() {
        if (state instanceof OpenState) {
            return "Open";
        }
        if (state instanceof FullState) {
            return "Full";
        }
        if (state instanceof ClosedState) {
            return "Closed";
        }
        return state.getClass().getSimpleName();
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getAvailableSeats() {
        return Math.max(0, capacity - registeredParticipants.size());
    }

    public boolean isWaitlistAllowed() {
        return waitlistAllowed;
    }

    public void setWaitlistAllowed(boolean waitlistAllowed) {
        this.waitlistAllowed = waitlistAllowed;
    }

    public List<Participant> getRegisteredParticipants() {
        return Collections.unmodifiableList(registeredParticipants);
    }

    public Queue<Participant> getWaitlist() {
        return new LinkedList<>(waitlist);
    }

    public boolean isRegistered(Participant p) {
        return p != null && registeredParticipants.contains(p);
    }

    public boolean isWaitlisted(Participant p) {
        return p != null && waitlist.contains(p);
    }

    public boolean addRegisteredParticipant(Participant p) {
        if (p == null || registeredParticipants.contains(p)) {
            return false;
        }
        return registeredParticipants.add(p);
    }

    public boolean removeRegisteredParticipant(Participant p) {
        if (p == null) {
            return false;
        }
        return registeredParticipants.remove(p);
    }

    public boolean addToWaitlist(Participant p) {
        if (p == null || waitlist.contains(p)) {
            return false;
        }
        return waitlist.offer(p);
    }

    public boolean removeFromWaitlist(Participant p) {
        if (p == null) {
            return false;
        }
        return waitlist.remove(p);
    }

    public boolean hasWaitlistedParticipants() {
        return !waitlist.isEmpty();
    }

    public Participant pollNextWaitlisted() {
        return waitlist.poll();
    }

    @Override
    public String toString() {
        return title + " [" + id + "] (" + getStatus() + ", "
                + getAvailableSeats() + "/" + capacity + " seats, waitlist: " + waitlist.size() + ")";
    }
}
