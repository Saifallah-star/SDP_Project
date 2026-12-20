package com.campus.events.model.strategy;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

public class StaffOnlyPolicy implements RegistrationPolicy {

    private static final String STAFF_ROLE = "Staff";

    @Override
    public boolean isEligible(Participant participant, Event event) {
        return participant != null && STAFF_ROLE.equalsIgnoreCase(participant.getRole());
    }

    @Override
    public String getName() {
        return "Staff Priority Only";
    }
}