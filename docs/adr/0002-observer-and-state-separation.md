# Observer Notifications Separated from State Promotion

- **Status**: accepted

We will extend the `Event` contract from `origin/state-pattern` to implement `Subject` while keeping waitlist promotion inside `FullState.cancel()`, notifying observers only on actual domain changes, and auto-attaching shared singleton instances of `ParticipantNotice`, `ActivityAuditLog`, and `WaitlistHandler` inside `Event`'s constructor.

## Considered Options

- **Keep promotion in `FullState.cancel()`, observers only react/log/record**: Preserves `StatePatternDemo` and existing State-pattern behavior, avoids re-entrant `Event` mutations inside `Observer.update()`, and keeps UI updates in `NotificationController` while shared `ParticipantNotice`, `ActivityAuditLog`, and `WaitlistHandler` singletons maintain unified in-memory logs and console output across all events.
- **Move waitlist promotion into `WaitlistHandler.update()`**: Forces `FullState.cancel()` to stop promoting, breaks `StatePatternDemo` unless `WaitlistHandler` is attached, and risks re-entrant `notifyObservers(...)` cycles during state transitions.
- **Per-event observer instances attached only in `JavaFXMainView`**: Fragments the audit/notice log per event and leaves `Event` instances created outside the GUI without model observers.

## Consequences

- `Event` notifies observers only when state, capacity, registrations, or waitlist actually change (create, register, waitlist add, full transition, cancel, waitlist promotion, close/reopen), not on rejected attempts (duplicate registration, full without waitlist, closed event, invalid cancellation).
- Because `origin/state-pattern` may be merged when building `Event` + Observer + CSV while `origin/strategy-pattern`, `origin/command-pattern`, and `EventRegistrationFacade` remain outside this role's scope, full project compilation with the edited `controller/` and `JavaFXMainView` waits until those teammate branches and `EventRegistrationFacade` are integrated.
