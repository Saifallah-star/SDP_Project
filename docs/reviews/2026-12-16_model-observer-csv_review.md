# Code Review Report: model-observer-csv

- **Date**: 2026-12-16
- **Base Ref**: `e50e5f6`
- **HEAD**: `a54cb3f` (+ working-tree implementation)
- **Spec Source**: `GLOSSARY.md`, `docs/adr/0001-normalized-csv-persistence.md`, `docs/adr/0002-observer-and-state-separation.md`
- **Status**: PASSED (all `[MAJOR]` functional/drift issues fixed and re-verified)

## Executive Summary

- **Standards & Security Findings**: 6 Major, 3 Nit (initial scan) -> critical persistence/duplication/synchronization/parser issues remediated; remaining items are scope-constrained (`pom.xml` has no JUnit, JavaFX UI not compiled without teammate branches).
- **Spec & AST Drift Findings**: 2 Major, 3 Nit (initial scan) -> both Majors (`WaitlistHandler` false positive on `"Event created"`, `CsvCampusDataStore` stale `"Full"` status override) and `OpenState` re-entry + multiline CSV Nits remediated.
- **Worst Standards Finding (initial)**: `CsvCampusDataStore` split quoted multiline CSV records with `Files.readAllLines`, wrote non-atomically, and controllers lacked try/catch persistence guards.
- **Worst Spec Finding (initial)**: `WaitlistHandler` matched `"waitlist"` substrings, causing `"Event created (capacity: ..., waitlist: ...)"` to be logged as a waitlist event.

---

## Standards & Security Review (Initial Findings & Resolution)

- **[MAJOR] `CsvCampusDataStore.java` — Broken Multiline CSV & Unclosed Quotes**: Fixed by replacing `Files.readAllLines` + per-line parsing with a streaming character parser (`parseCsvRecords`) that preserves quoted newlines and rejects unclosed quotes.
- **[MAJOR] `CsvCampusDataStore.java` — Non-Atomic Writes & Hydration Invariant Checks**: Fixed by writing via a `.tmp` sibling and `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)` (`writeLinesAtomically`), and guarding `hydrateRegistrations` against cross-list duplicates and seat capacity overflow.
- **[MAJOR] `CsvCampusDataStore.java` — CSV Formula Injection**: Deferred/noted for local-only store; quoting leading `=`, `+`, `-`, `@` with `'` would mutate round-tripped Java strings unless stripped on read.
- **[MAJOR] `Event.java` & `WaitlistHandler.java` — Substring Matching & State Mutators**: Fixed `WaitlistHandler` to match exact domain action prefixes/clauses (`Added to waitlist:`, `Removed from waitlist:`, `; promoted from waitlist:`). Public mutators (`addRegisteredParticipant`, `addToWaitlist`, etc.) remain public to preserve compatibility with `StatePatternDemo` and `origin/state-pattern` tests.
- **[MAJOR] `AbstractObserverLog.java` — Unsynchronized List & Stdout Output**: Synchronized `update`, `getRecords`, and `clear`, returning immutable `List.copyOf(records)` snapshots; console echoing retained per user decision.
- **[MAJOR] `EventController.java` & `RegistrationController.java` — Unhandled Persistence Errors & Duplication**: Wrapped CSV load/save calls in `try/catch (RuntimeException)` surfacing errors via `view.showError(...)`, and extracted `executeRegistrationCommand` in `RegistrationController` to remove duplicate command execution/save/sync logic.
- **[NIT] `Event.java` & `NotificationController.java`**: Preserved `origin/state-pattern` `Event.getStatus()` and existing `NotificationController` formatting.
- **[NIT] Test Hygiene**: Updated `CsvCampusDataStoreTest` to delete temporary directories in `finally` blocks.

---

## Spec Review (Goldfish & AST Drift Audit)

- **Missing Features**: None in scope (`EventRegistrationFacade`, `RegistrationPolicy`, and `Command` remain out-of-scope until teammate branches integrate).
- **Architectural Divergence / Scope Creep**: None.
- **[MAJOR] Resolved — `WaitlistHandler` false positive on event creation**: `WaitlistHandler.isWaitlistAction` now matches exact waitlist action patterns and is regression-tested in `ConcreteObserversTest`.
- **[MAJOR] Resolved — `CsvCampusDataStore` stale `"Full"` status override**: `hydrateRegistrations` now derives `FullState` vs `OpenState` strictly from `event.getAvailableSeats() <= 0` (preserving explicit `"Closed"`), regression-tested in `CsvCampusDataStoreTest`.
- **[NIT] Resolved — `OpenState.register()` re-entry**: Updated `OpenState` line 14 to delegate to `e.getState().register(e, p)` instead of re-entering `Event.register(p)`.
- **[NIT] Resolved — Multiline CSV parsing**: Fixed via `parseCsvRecords` and verified in `CsvCampusDataStoreTest.testMultilineCsvAndStateConsistency`.
- **[NIT] Noted — `StatePatternDemo` role casing**: Pre-existing `origin/state-pattern` demo uses `"STUDENT"`/`"STAFF"`; left intact to avoid altering teammate test expectations.
