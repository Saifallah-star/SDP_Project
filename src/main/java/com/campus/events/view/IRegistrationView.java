package com.campus.events.view;

import com.campus.events.model.entity.Event;
import com.campus.events.model.entity.Participant;
import java.util.List;
import java.util.Queue;

public interface IRegistrationView {
    void showParticipants(List<Participant> list);
    void showWaitlist(Queue<Participant> queue);
    void selectEvent(Event event);
    void showMessage(String msg);
    void showError(String msg);
}
