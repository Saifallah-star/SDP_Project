package com.campus.events.Model.State;

import com.campus.events.Model.Entity.Event;
import com.campus.events.Model.Entity.Participant;
import com.campus.events.Model.State.Concrete.ClosedState;
import com.campus.events.Model.State.Concrete.FullState;
import com.campus.events.Model.State.Concrete.OpenState;

import java.time.LocalDate;

public class StatePatternDemo {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("=== Campus Event Management: State Pattern Verification ===");

        Participant p1 = new Participant("P-001", "Alice Hassan", "STUDENT");
        Participant p2 = new Participant("P-002", "Omar Adel", "STAFF");
        Participant p3 = new Participant("P-003", "Nadia Tarek", "STUDENT");
        Participant p4 = new Participant("P-004", "Karim Nabil", "STUDENT");

        // 1. Create event with capacity = 2 (OpenState, waitlistAllowed = false)
        Event event = new Event("EV-001", "Design Patterns Workshop", LocalDate.of(2026, 12, 20), 2, false);
        printEvent("1. Created event (capacity=2, waitlistAllowed=false)", event);
        verify("Initial state is OpenState", event.getState() instanceof OpenState);
        verify("Initial available seats == 2", event.getAvailableSeats() == 2);

        // 2. Register Participant 1 and Participant 2 -> automatic transition to FullState
        boolean r1 = event.register(p1);
        printEvent("2a. Registered P1 (" + r1 + ")", event);
        verify("P1 registration succeeds", r1);
        verify("State remains OpenState after P1", event.getState() instanceof OpenState);
        verify("Available seats == 1 after P1", event.getAvailableSeats() == 1);

        boolean r2 = event.register(p2);
        printEvent("2b. Registered P2 (" + r2 + ")", event);
        verify("P2 registration succeeds", r2);
        verify("State automatically transitions to FullState after P2", event.getState() instanceof FullState);
        verify("Available seats == 0 after P2", event.getAvailableSeats() == 0);

        // 3. Attempt duplicate registration -> rejected (false)
        boolean dup = event.register(p1);
        printEvent("3. Duplicate registration for P1 (" + dup + ")", event);
        verify("Duplicate registration in FullState is rejected", !dup);

        // 4. Attempt to register Participant 3 when waitlistAllowed = false -> rejected (false)
        boolean r3NoWaitlist = event.register(p3);
        printEvent("4. Register P3 with waitlistAllowed=false (" + r3NoWaitlist + ")", event);
        verify("P3 rejected when full and waitlistAllowed=false", !r3NoWaitlist);
        verify("Waitlist remains empty", event.getWaitlist().isEmpty());

        // 5. Enable waitlist and register Participant 3 -> added to waitlist, stays FullState
        event.setWaitlistAllowed(true);
        boolean r3Waitlist = event.register(p3);
        printEvent("5. Enabled waitlist & registered P3 (" + r3Waitlist + ")", event);
        verify("P3 waitlisted when full and waitlistAllowed=true", r3Waitlist);
        verify("P3 is on waitlist", event.isWaitlisted(p3));
        verify("P3 is not yet registered", !event.isRegistered(p3));
        verify("State remains FullState", event.getState() instanceof FullState);

        // 5b. Duplicate waitlist registration -> rejected (false)
        boolean dupWaitlist = event.register(p3);
        verify("Duplicate waitlist registration for P3 is rejected", !dupWaitlist);

        // 6. Cancel Participant 1 -> P3 automatically promoted, state remains FullState
        boolean c1 = event.cancel(p1);
        printEvent("6. Canceled P1 (" + c1 + ") -> P3 promoted", event);
        verify("P1 cancellation succeeds", c1);
        verify("P1 removed from registered participants", !event.isRegistered(p1));
        verify("P3 automatically promoted to registered participants", event.isRegistered(p3));
        verify("Waitlist is now empty", event.getWaitlist().isEmpty());
        verify("State remains FullState after promotion", event.getState() instanceof FullState);
        verify("Available seats == 0 after promotion", event.getAvailableSeats() == 0);

        // 7. Cancel Participant 2 (waitlist empty) -> seat opens, transitions back to OpenState
        boolean c2 = event.cancel(p2);
        printEvent("7. Canceled P2 (" + c2 + ") -> transitions to OpenState", event);
        verify("P2 cancellation succeeds", c2);
        verify("Available seats == 1", event.getAvailableSeats() == 1);
        verify("State transitions back to OpenState", event.getState() instanceof OpenState);

        // 7b. Duplicate registration in OpenState -> rejected (false)
        boolean dupOpen = event.register(p3);
        verify("Duplicate registration in OpenState is rejected", !dupOpen);

        // 8. Attempt invalid cancellation for unregistered user -> rejected (false)
        boolean invalidCancel = event.cancel(p4);
        printEvent("8. Invalid cancellation for unregistered P4 (" + invalidCancel + ")", event);
        verify("Unregistered participant cancellation is rejected", !invalidCancel);

        // 9. Close the event (ClosedState) -> both register and cancel rejected (false)
        event.closeEvent();
        printEvent("9. Closed event", event);
        verify("State is ClosedState", event.getState() instanceof ClosedState);

        boolean regClosed = event.register(p4);
        boolean cancelClosed = event.cancel(p3);
        printEvent("9b. Register P4 (" + regClosed + ") & Cancel P3 (" + cancelClosed + ") while closed", event);
        verify("Registration rejected while ClosedState", !regClosed);
        verify("Cancellation rejected while ClosedState", !cancelClosed);
        verify("State remains ClosedState after rejected operations", event.getState() instanceof ClosedState);
        verify("P3 remains registered while closed", event.isRegistered(p3));

        System.out.println("\n=== Summary: " + passed + " passed, " + failed + " failed ===");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void printEvent(String step, Event event) {
        System.out.println("\n[" + step + "]");
        System.out.println("  State:      " + event.getState().getClass().getSimpleName() + " (" + event.getStatus() + ")");
        System.out.println("  Seats:      " + event.getAvailableSeats() + "/" + event.getCapacity() + " available");
        System.out.println("  Registered: " + event.getRegisteredParticipants());
        System.out.println("  Waitlist:   " + event.getWaitlist());
    }

    private static void verify(String description, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + description);
        } else {
            failed++;
            System.out.println("  [FAIL] " + description);
        }
    }
}
