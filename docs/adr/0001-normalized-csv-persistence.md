# Normalized CSV Persistence Behind a Model Repository

- **Status**: accepted

We chose three normalized read/write CSV files under `data/` (`events.csv`, `participants.csv`, and `registrations.csv`) accessed through a Model-owned repository interface, with `EventController`, `RegistrationController`, and `JavaFXMainView` minimally wired to load on startup and save immediately after each mutation.

## Considered Options

- **Three normalized CSV files (`events.csv`, `participants.csv`, `registrations.csv`) with read/write persistence**: Pure Java 21 (no new `pom.xml` dependencies); `registrations.csv` records `(eventId, participantId, status, position)` so both confirmed seats and FIFO waitlist queue order persist without nested cell delimiters.
- **Two CSV files with semicolon-delimited ID lists in `events.csv`**: Fewer files, but mixes relational collections into single CSV cells and complicates escaping/parsing.
- **JSON file via Gson/Jackson or custom parser**: Natural nested representation for an event's participants and waitlist, but requires adding a Maven dependency to `pom.xml` or maintaining a fragile hand-rolled JSON parser.
- **Read-only startup seed CSV**: Keeps `Run demo` data identical on every launch, but loses user-created events, participants, and registrations on exit.

## Consequences

- If `data/` or its CSV files are missing on startup, the repository creates `data/` and seeds initial mock campus events, participants, and registrations.
- Controllers initialize `nextEventNumber` (`EV-xxx`) and `nextParticipantNumber` (`P-xxx`) above the highest IDs loaded from CSV so new records and `Run demo` do not collide with persisted IDs.
- CSV hydration populates `Event` registrations, waitlist queue, and `EventState` directly without triggering `notifyObservers(...)`, preventing spurious startup notices and audit entries.
- `Event.date` remains `java.time.LocalDate` (serialized as ISO `YYYY-MM-DD`) to match both `EventController` and `origin/state-pattern`, overriding the `date: String` draft in the early UML diagram.
