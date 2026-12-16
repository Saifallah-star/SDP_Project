package com.campus.events.Observer.Interface;

import com.campus.events.Model.Entity.Event;

/**
 * Receives notifications when a monitored {@link Event} changes state or registrations.
 */
public interface Observer {
    void update(Event event, String message);
}
