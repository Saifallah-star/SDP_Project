package com.campus.events.model;

/**
 * Receives notifications when a monitored {@link Event} changes state or registrations.
 */
public interface Observer {
    void update(Event event, String message);
}
