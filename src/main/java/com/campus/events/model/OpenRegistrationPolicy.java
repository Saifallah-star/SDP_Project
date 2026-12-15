package com.campus.events.model;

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