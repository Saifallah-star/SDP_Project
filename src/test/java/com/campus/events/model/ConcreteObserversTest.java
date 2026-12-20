package com.campus.events.Model;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Observer.Concrete.ActivityAuditLog;
import com.campus.events.Observer.Concrete.ParticipantNotice;
import com.campus.events.Observer.Concrete.WaitlistHandler;

import java.time.LocalDate;

public class ConcreteObserversTest {
    public static void main(String[] args) {
        testSharedLogsAcrossEventsAndWaitlistFiltering();
        System.out.println("ConcreteObserversTest passed.");
    }

    private static void testSharedLogsAcrossEventsAndWaitlistFiltering() {
        ParticipantNotice notice = ParticipantNotice.getInstance();
        ActivityAuditLog audit = ActivityAuditLog.getInstance();
        WaitlistHandler waitlistHandler = WaitlistHandler.getInstance();

        notice.clear();
        audit.clear();
        waitlistHandler.clear();

        Event event1 = new Event("EV-301", "Robotics Talk", LocalDate.of(2026, 12, 21), 1, true);
        Event event2 = new Event("EV-302", "Security Clinic", LocalDate.of(2026, 12, 23), 2, false);

        Participant alice = new Participant("P-301", "Alice", "Student");
        Participant omar = new Participant("P-302", "Omar", "Staff");
        Participant nadia = new Participant("P-303", "Nadia", "Student");

        // Event creation message mentioning "waitlist: false" must NOT trigger WaitlistHandler
        event1.notifyObservers("Event created (capacity: 1, waitlist: true)");
        ModelObserverTest.assertEquals(0, waitlistHandler.getWaitlistEvents().size(),
                "Event creation notice must not trigger WaitlistHandler");

        // Register on event1 (fills capacity = 1)
        ModelObserverTest.assertTrue(event1.register(alice), "Alice registered on event1");
        // Waitlist on event1
        ModelObserverTest.assertTrue(event1.register(omar), "Omar waitlisted on event1");
        // Register on different event2 -> must go into the SAME shared logs
        ModelObserverTest.assertTrue(event2.register(nadia), "Nadia registered on event2");
        // Cancel Alice on event1 -> promotes Omar from waitlist
        ModelObserverTest.assertTrue(event1.cancel(alice), "Alice cancelled on event1");

        ModelObserverTest.assertEquals(5, notice.getNotices().size(),
                "Shared ParticipantNotice should record all 5 updates across both events");
        ModelObserverTest.assertEquals(5, audit.getEntries().size(),
                "Shared ActivityAuditLog should record all 5 updates across both events");
        ModelObserverTest.assertEquals(2, waitlistHandler.getWaitlistEvents().size(),
                "WaitlistHandler should record only the waitlist add and waitlist promotion");

        // Ensure WaitlistHandler did not corrupt state: Omar is registered, waitlist is empty
        ModelObserverTest.assertTrue(event1.isRegistered(omar), "Omar should be promoted");
        ModelObserverTest.assertTrue(event1.getWaitlist().isEmpty(), "Waitlist should be empty");
    }
}
