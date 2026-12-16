package com.campus.events.Observer.Interface;

/**
 * Subject interface in the Observer pattern for attaching, detaching, and notifying observers.
 */
public interface Subject {
    void registerObserver(Observer observer);

    void removeObserver(Observer observer);

    void notifyObservers(String message);
}
