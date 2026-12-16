package com.campus.events.Observer.Concrete;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Observer.Interface.Observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared base for in-memory model observers that record formatted notifications and echo to stdout.
 */
abstract class AbstractObserverLog implements Observer {
    private final String prefix;
    private final List<String> records = new ArrayList<>();

    protected AbstractObserverLog(String prefix) {
        this.prefix = prefix;
    }

    @Override
    public final synchronized void update(Event event, String message) {
        if (event == null || message == null || message.isBlank()) {
            return;
        }
        String formatted = formatEntry(event, message);
        if (formatted == null) {
            return;
        }
        records.add(formatted);
        System.out.println(prefix + " " + formatted);
    }

    protected abstract String formatEntry(Event event, String message);

    public synchronized List<String> getRecords() {
        return List.copyOf(records);
    }

    public synchronized void clear() {
        records.clear();
    }
}
