# Campus Event Management

Manages campus events, participant registrations, role-based eligibility policies, waitlists, and registration notifications.

## Language

**Event**:
A scheduled campus activity identified by a unique ID, title, calendar date, seat capacity, waitlist allowance, and status.
_Avoid_: Session, meeting, activity

**Participant**:
An individual with an ID, name, and campus role (`Student` or `Staff`) who can register for or cancel attendance at events.
_Avoid_: User, attendee, member, guest

**Registration**:
A confirmed seat assignment linking a participant to an event.
_Avoid_: Booking, enrollment, ticket

**Waitlist**:
A first-in, first-out queue of participants waiting for a seat on a full event when waitlisting is allowed.
_Avoid_: Standby list, holding queue

**Waitlist Promotion**:
The automatic move of the next waitlisted participant into a confirmed registration when a registered participant cancels on a full event.
_Avoid_: Backfill, seat upgrade

**Registration Policy**:
An eligibility rule that determines whether a participant qualifies to register for an event (such as open to all roles or staff priority only).
_Avoid_: Access rule, permission filter

**Event Status**:
The current registration lifecycle state of an event (`Open`, `Full`, or `Closed`).
_Avoid_: Availability flag, stage

**Participant Notice**:
A notice emitted when an event's capacity, registration, or waitlist changes.
_Avoid_: Alert, message

**Activity Audit Log**:
A chronological record of event creation, registration, cancellation, and waitlist activity maintained across all events.
_Avoid_: Trace, system log
