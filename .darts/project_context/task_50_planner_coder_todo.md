# Planner-Coder Todo — 50
**Requirement:** For every reservation created or initated from the application it has to add a record in the DB in reservation saying New reservation is created from the asssociated funing round and it has to display it in the dashboard list of reservations as well. 

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- core/src/main/java/com/darts/core/service/impl/SetAsideApplicationServiceImpl.java: uses applicationRepository, fundingRoundRepository
- web/src/main/java/com/darts/web/controller/SetAsideApplicationController.java: handles /api/v1/set-aside-applications
- client/src/components/ApplicationDashboard.jsx: displays applications list
- client/src/components/ReservationWizard.jsx: handles reservation creation

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- core/src/main/java/com/darts/core/service/impl/SetAsideApplicationServiceImpl.java: update createApplication to include default note "New reservation is created from the associated funding round" when fundingRoundId is present.
- client/src/components/ApplicationDashboard.jsx: ensure the "Notes" column or the new reservation record is visible and reflects the creation message.

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Backend update: default note for new reservations | core/src/main/java/com/darts/core/service/impl/SetAsideApplicationServiceImpl.java | completed | — |
| T-002 | Frontend UI update: display reservation creation message in dashboard | client/src/components/ApplicationDashboard.jsx | completed | T-001 |
