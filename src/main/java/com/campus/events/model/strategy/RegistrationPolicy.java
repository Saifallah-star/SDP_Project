package com.campus.events.model;

public interface RegistrationPolicy {

    boolean isEligible(Participant participant, Event event);
    String getName();
}