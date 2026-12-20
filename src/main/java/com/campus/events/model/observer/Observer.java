package com.campus.events.model.observer;

import com.campus.events.model.entity.Event;

/**
 * Receives notifications when a monitored {@link Event} changes state or registrations.
 */
public interface Observer {
    void update(Event event, String message);
}
