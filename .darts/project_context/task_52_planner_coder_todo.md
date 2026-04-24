# Planner-Coder Todo — 52
**Requirement:** I attached the image i need this Same UI for after the every initiated reservations. And from the dashboard list of reservation user can click the reservation and can able to view the reservation home page which mentioned in the UI 

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- client/src/App.jsx: AppShell routing, handleInitiateReservation, handleSaveStepData, renderView
- client/src/components/FundingRoundPage.jsx: ReservationsTable component, row rendering

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- client/src/components/FundingRoundPage.jsx: Add `onViewReservation` prop to ReservationsTable and FundingRoundPage. Add onClick handler to table rows to trigger `onViewReservation(r.id)`.
- client/src/App.jsx: Pass `onViewReservation={(id) => { setReservationId(id); setCurrentView('reservation-home'); }}` to FundingRoundPage. Update handleSaveStepData to handle missing step1Data/step2Data by pulling from reservation object.

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Frontend UI — Enhance FundingRoundPage for navigation and update ReservationHomePage UI | client/src/components/FundingRoundPage.jsx, client/src/components/ReservationHomePage.jsx, client/src/components/ReservationHomePage.css | pending | — |
| T-002 | Entry points — Update App.jsx routing and wiring | client/src/App.jsx | pending | T-001 |
