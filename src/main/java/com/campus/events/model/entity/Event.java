package com.campus.events.model.entity;

import com.campus.events.model.state.ClosedState;
import com.campus.events.model.state.EventState;
import com.campus.events.model.state.FullState;
import com.campus.events.model.state.OpenState;
import com.campus.events.model.observer.ActivityAuditLog;
import com.campus.events.model.observer.Observer;
import com.campus.events.model.observer.ParticipantNotice;
import com.campus.events.model.observer.Subject;
import com.campus.events.model.observer.WaitlistHandler;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class Event implements Subject {
    private final String id;
    private final String title;
    private final LocalDate date;
    private final int capacity;
    private boolean waitlistAllowed;
    private EventState state;
    private final List<Participant> registeredParticipants = new ArrayList<>();
    private final Queue<Participant> waitlist = new LinkedList<>();
    private final List<Observer> observers = new ArrayList<>();

    public Event(String id, String title, LocalDate date, int capacity, boolean waitlistAllowed) {
        this.id = Objects.requireNonNull(id, "Event id cannot be null");
        this.title = Objects.requireNonNull(title, "Event title cannot be null");
        this.date = Objects.requireNonNull(date, "Event date cannot be null");
        this.capacity = Math.max(0, capacity);
        this.waitlistAllowed = waitlistAllowed;
        this.state = (this.capacity <= 0) ? new FullState() : new OpenState();
        attachDefaultObservers();
    }

    private void attachDefaultObservers() {
        registerObserver(ParticipantNotice.getInstance());
        registerObserver(ActivityAuditLog.getInstance());
        registerObserver(WaitlistHandler.getInstance());
    }

    @Override
    public void registerObserver(Observer observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        for (Observer observer : new ArrayList<>(observers)) {
            observer.update(this, message);
        }
    }

    public boolean register(Participant p) {
        boolean wasFull = state instanceof FullState;
        boolean wasRegistered = isRegistered(p);
        boolean wasWaitlisted = isWaitlisted(p);

        boolean succeeded = state.register(this, p);
        if (!succeeded || p == null) {
            return false;
        }

        if (isRegistered(p) && !wasRegistered) {
            String suffix = (state instanceof FullState && !wasFull) ? " (event is now Full)" : "";
            notifyObservers("Registered: " + formatParticipant(p) + suffix);
        } else if (isWaitlisted(p) && !wasWaitlisted) {
            notifyObservers("Added to waitlist: " + formatParticipant(p));
        }
        return true;
    }

    public boolean cancel(Participant p) {
        boolean wasRegistered = isRegistered(p);
        boolean wasWaitlisted = isWaitlisted(p);
        boolean wasFull = state instanceof FullState;
        List<Participant> beforeWaitlist = new ArrayList<>(waitlist);

        boolean succeeded = state.cancel(this, p);
        if (!succeeded || p == null) {
            return false;
        }

        if (wasWaitlisted && !isWaitlisted(p)) {
            notifyObservers("Removed from waitlist: " + formatParticipant(p));
        } else if (wasRegistered) {
            List<Participant> promoted = findPromotedParticipants(beforeWaitlist);
            if (!promoted.isEmpty()) {
                StringBuilder promotedNames = new StringBuilder();
                for (int i = 0; i < promoted.size(); i++) {
                    if (i > 0) {
                        promotedNames.append(", ");
                    }
                    promotedNames.append(formatParticipant(promoted.get(i)));
                }
                notifyObservers("Cancelled registration: " + formatParticipant(p)
                        + "; promoted from waitlist: " + promotedNames);
            } else if (wasFull && state instanceof OpenState) {
                notifyObservers("Cancelled registration: " + formatParticipant(p)
                        + " (seat opened: " + getAvailableSeats() + " available)");
            } else {
                notifyObservers("Cancelled registration: " + formatParticipant(p));
            }
        }
        return true;
    }

    public List<Participant> findPromotedParticipants(List<Participant> beforeWaitlist) {
        List<Participant> promoted = new ArrayList<>();
        if (beforeWaitlist == null) {
            return promoted;
        }
        for (Participant candidate : beforeWaitlist) {
            if (candidate != null && !isWaitlisted(candidate) && isRegistered(candidate)) {
                promoted.add(candidate);
            }
        }
        return promoted;
    }

    private String formatParticipant(Participant p) {
        return p.getName() + " [" + p.getId() + "]";
    }

    public EventState getState() {
        return state;
    }

    public void setState(EventState state) {
        this.state = Objects.requireNonNull(state, "Event state cannot be null");
    }

    public void closeEvent() {
        if (state instanceof ClosedState) {
            return;
        }
        setState(new ClosedState());
        notifyObservers("Event closed");
    }

    public void openEvent() {
        boolean wasClosed = state instanceof ClosedState;
        if (getAvailableSeats() > 0) {
            if (!(state instanceof OpenState)) {
                setState(new OpenState());
            }
        } else if (!(state instanceof FullState)) {
            setState(new FullState());
        }
        if (wasClosed) {
            notifyObservers("Event reopened (" + getStatus() + ")");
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
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Event that)) {
            return false;
        }
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return title + " [" + id + "] (" + getStatus() + ", "
                + getAvailableSeats() + "/" + capacity + " seats, waitlist: " + waitlist.size() + ")";
    }
}
