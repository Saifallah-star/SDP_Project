package com.campus.events.controller;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Observer.Interface.Observer;
import com.campus.events.view.INotificationView;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NotificationController implements Observer {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final INotificationView view;
    private final EventController eventController;

    public NotificationController(INotificationView view, EventController eventController) {
        this.view = view;
        this.eventController = eventController;
        this.eventController.attachObserver(this);
    }

    @Override
    public void update(Event event, String message) {
        String time = LocalTime.now().format(TIME_FMT);
        String eventLabel = event.getTitle() + " [" + event.getId() + "]";
        view.appendNotice(eventLabel + " - " + message);
        view.appendAudit(String.format("[%s] %s | %s (seats: %d/%d, waitlist: %d)",
                time, eventLabel, message, event.getAvailableSeats(),
                event.getCapacity(), event.getWaitlist().size()));
    }
}
