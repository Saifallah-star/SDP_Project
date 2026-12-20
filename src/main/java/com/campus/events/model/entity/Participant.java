package com.campus.events.Model.Entity;

import java.util.Objects;

public class Participant {
    private final String id;
    private final String name;
    private final String role;

    public Participant(String id, String name, String role) {
        this.id = Objects.requireNonNull(id, "Participant id cannot be null");
        this.name = Objects.requireNonNull(name, "Participant name cannot be null");
        this.role = Objects.requireNonNull(role, "Participant role cannot be null");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Participant that)) {
            return false;
        }
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + id + ", " + role + ")";
    }
}
