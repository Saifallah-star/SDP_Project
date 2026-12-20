package com.campus.events.model.repository;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;

import java.util.List;

/**
 * Abstraction for persisting and loading campus events, participants, and registrations.
 */
public interface CampusDataRepository {
    List<Participant> loadParticipants();

    List<Event> loadEvents();

    default List<Event> loadEvents(List<Participant> participants) {
        return loadEvents();
    }

    void saveParticipants(List<Participant> participants);

    void saveEvents(List<Event> events);

    default void saveAll(List<Event> events, List<Participant> participants) {
        saveParticipants(participants);
        saveEvents(events);
    }

    /**
     * Computes the next numeric ID suffix above any existing {@code PREFIX-NNN} identifiers.
     */
    static int nextSequenceNumber(List<String> ids) {
        int max = 0;
        if (ids != null) {
            for (String id : ids) {
                if (id == null) {
                    continue;
                }
                int dash = id.lastIndexOf('-');
                if (dash >= 0 && dash + 1 < id.length()) {
                    try {
                        max = Math.max(max, Integer.parseInt(id.substring(dash + 1)));
                    } catch (NumberFormatException ignored) {
                        // Ignore non-numeric suffixes
                    }
                }
            }
        }
        return max + 1;
    }
}
