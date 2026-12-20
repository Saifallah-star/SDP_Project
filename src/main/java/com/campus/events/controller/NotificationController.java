package com.campus.events.controller;

import com.campus.events.model.entity.Event;
import com.campus.events.model.observer.ActivityAuditLog;
import com.campus.events.model.observer.Observer;
import com.campus.events.model.observer.ParticipantNotice;
import com.campus.events.view.INotificationView;

public class NotificationController implements Observer {
    private final INotificationView view;

    public NotificationController(INotificationView view, EventController eventController) {
        this.view = view;
        eventController.attachObserver(this);
    }

    @Override
    public void update(Event event, String message) {
        view.appendNotice(ParticipantNotice.formatNotice(event, message));
        view.appendAudit(ActivityAuditLog.formatAudit(event, message));
    }
}
