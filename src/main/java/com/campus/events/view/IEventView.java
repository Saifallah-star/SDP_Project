package com.campus.events.view;

import com.campus.events.Model.Entity.Event;
import java.util.List;

public interface IEventView {
    void showEvents(List<Event> events);
    void showMessage(String msg);
    void showError(String msg);
}
