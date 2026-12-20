package com.campus.events.model.strategy;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

public interface RegistrationPolicy {

    boolean isEligible(Participant participant, Event event);
    String getName();
}