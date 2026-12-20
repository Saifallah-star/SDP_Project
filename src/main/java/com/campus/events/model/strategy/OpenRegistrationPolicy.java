package com.campus.events.model.strategy;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

public class OpenRegistrationPolicy implements RegistrationPolicy {

    @Override
    public boolean isEligible(Participant participant, Event event) {
        return participant != null;
    }

    @Override
    public String getName() {
        return "Open (All Roles)";
    }
}