package com.campus.events.Model;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Observer.Interface.Observer;
import com.campus.events.Observer.Interface.Subject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ModelObserverTest {
    public static void main(String[] args) {
        testSubjectRegisterRemoveAndNotifyOnRegistration();
        testNotificationsOnChangesOnly();
        System.out.println("ModelObserverTest passed.");
    }

    private static void testSubjectRegisterRemoveAndNotifyOnRegistration() {
        Event event = new Event("EV-100", "AI Seminar", LocalDate.of(2026, 12, 20), 2, true);
        if (!(event instanceof Subject)) {
            throw new AssertionError("Event must implement Subject");
        }

        List<String> received = new ArrayList<>();
        Observer spy = (e, msg) -> received.add(e.getId() + ":" + msg);
        event.registerObserver(spy);
        event.registerObserver(spy); // duplicate observer ignored

        Participant alice = new Participant("P-100", "Alice Hassan", "Student");
        boolean registered = event.register(alice);
        assertTrue(registered, "First registration should succeed");
        assertEquals(1, received.size(), "Observer should receive 1 notification");
        assertTrue(received.get(0).contains("Alice Hassan"), "Message should identify participant");

        event.removeObserver(spy);
        Participant omar = new Participant("P-101", "Omar Adel", "Staff");
        assertTrue(event.register(omar), "Second registration should succeed");
        assertEquals(1, received.size(), "Removed observer must not receive further notifications");
    }

    private static void testNotificationsOnChangesOnly() {
        Event event = new Event("EV-101", "Cloud Lab", LocalDate.of(2026, 12, 22), 2, false);
        List<String> messages = new ArrayList<>();
        event.registerObserver((e, msg) -> messages.add(msg));

        Participant p1 = new Participant("P-201", "Alice", "Student");
        Participant p2 = new Participant("P-202", "Omar", "Staff");
        Participant p3 = new Participant("P-203", "Nadia", "Student");
        Participant p4 = new Participant("P-204", "Karim", "Student");

        assertTrue(event.register(p1), "P1 register");
        assertTrue(event.register(p2), "P2 register fills event");
        assertEquals(2, messages.size(), "Two notifications for P1 and P2");
        assertTrue(messages.get(1).toLowerCase().contains("full"), "Second notification should mention Full");

        // Rejections must emit zero notifications
        assertTrue(!event.register(p1), "Duplicate rejected");
        assertTrue(!event.register(p3), "Full without waitlist rejected");
        assertEquals(2, messages.size(), "Rejected registrations must not notify");

        // Waitlist add
        event.setWaitlistAllowed(true);
        assertTrue(event.register(p3), "P3 added to waitlist");
        assertEquals(3, messages.size(), "Waitlist add must notify");
        assertTrue(messages.get(2).toLowerCase().contains("waitlist"), "Message should mention waitlist");

        // Cancel triggers promotion
        assertTrue(event.cancel(p1), "Cancel P1 succeeds");
        assertEquals(4, messages.size(), "Cancel with promotion must notify");
        assertTrue(messages.get(3).contains("Nadia"), "Promotion notice should mention promoted participant");

        // Cancel opens seat (Full -> Open)
        assertTrue(event.cancel(p2), "Cancel P2 succeeds");
        assertEquals(5, messages.size(), "Cancel opening seat must notify");
        assertTrue(messages.get(4).toLowerCase().contains("open"), "Message should mention open seat");

        // Invalid cancel must not notify
        assertTrue(!event.cancel(p4), "Invalid cancel rejected");
        assertEquals(5, messages.size(), "Invalid cancel must not notify");

        // Close / idempotent close / rejected while closed / reopen
        event.closeEvent();
        assertEquals(6, messages.size(), "Closing event must notify");
        event.closeEvent();
        assertEquals(6, messages.size(), "Closing already-closed event must not notify");
        assertTrue(!event.register(p4), "Register while closed rejected");
        assertTrue(!event.cancel(p3), "Cancel while closed rejected");
        assertEquals(6, messages.size(), "Operations while closed must not notify");

        event.openEvent();
        assertEquals(7, messages.size(), "Reopening event must notify");
    }

    static void assertTrue(boolean condition, String msg) {
        if (!condition) {
            throw new AssertionError(msg);
        }
    }

    static void assertEquals(Object expected, Object actual, String msg) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }
}
