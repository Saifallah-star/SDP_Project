package com.campus.events.model.state;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

public interface EventState {
    boolean register(Event e, Participant p);

    boolean cancel(Event e, Participant p);
}
