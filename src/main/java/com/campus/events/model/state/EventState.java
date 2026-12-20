package com.campus.events.Model.State.Interface;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;

public interface EventState {
    boolean register(Event e, Participant p);

    boolean cancel(Event e, Participant p);
}
