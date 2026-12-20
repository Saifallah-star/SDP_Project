# Campus Event Management System

**Course:** CSE336s – Software Design Patterns (Fall 2026)
**Team ID:** `[Team ID]`

## Team Members
* **Saifallah Basem** – ` 2300142 `
* **Adam Ahmed** – `2300189`
* **Ahmed Mostafa Elsayed** – `2300195`
* **Mostafa Hamdy Mohamed** – `2300672`
* **Mina Ashraf Zaky Marid** – `2300497`

## Assigned Scenario
A **Campus Event Management & Registration System** that allows administrators and participants to create campus events, manage registrations and cancellations, enforce switchable eligibility policies, handle full-capacity waitlists, and broadcast real-time updates to independent observers (participant notices, audit logs, and UI notifications) with CSV data persistence.

## Implemented Design Patterns (6)
1. **MVC** (`model`, `view`, `controller`)
2. **Strategy** (`RegistrationPolicy`, `OpenRegistrationPolicy`, `StaffOnlyPolicy`)
3. **Observer** (`Subject`, `Observer`, `Event`, `ParticipantNotice`, `ActivityAuditLog`, `WaitlistHandler`, `NotificationController`)
4. **State** (`EventState`, `OpenState`, `FullState`, `ClosedState`)
5. **Command** (`Command`, `CommandInvoker`, `RegisterCommand`, `CancelCommand`)
6. **Facade** (`EventRegistrationFacade`)

## Environment & Requirements
* **Java Version:** JDK 17+ *(check `pom.xml` for exact configured version)*
* **Build Tool:** Apache Maven 3.8+
* **UI Framework:** JavaFX
* **Sample Data:** Located in `/data` (`events.csv`, `participants.csv`, `registrations.csv`)

## How to Run
### Option 1: Using Maven (Recommended)
```bash
mvn clean javafx:run
