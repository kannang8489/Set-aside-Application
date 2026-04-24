# Planner-Coder Todo — 13
**Requirement:** Build a full Set-Aside Application portal with: (1) Dashboard showing all Funding Rounds (past, current, closed) with their associated reservations; (2) A 5-step wizard to initiate a Reservation within an open Funding Round — each step has Save, Undo, and Previous/Next navigation; (3) Rich, production-quality UI throughout.

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `client/src/App.jsx`: imports LoginPage, RegisterPage, ApplicationDashboard, DiagnosticsView, Sidebar, Navbar; uses useAppState/useAppActions; view switch: dashboard→ApplicationDashboard, diagnostics→DiagnosticsView
- `client/src/main.jsx`: AppProvider, ThemeProvider wrap App
- `client/src/services/applicationService.js`: getApplicationsByMember, createApplication, submitApplication, updateApplication, deleteApplication, addAllocation, removeAllocation
- `client/src/components/atoms/index.js`: exports Button, Input, Card, ThemeToggle
- `client/src/context/index.js`: exports AppProvider, useAppState, useAppActions, ThemeProvider, useTheme

### Planned (add exactly these in T-002)
- `client/src/App.jsx`: add import FundingRoundDashboard, ReservationWizard; add view cases 'funding-rounds' and 'new-reservation'; add sidebar nav item 'funding-rounds'
- `client/src/components/Sidebar.jsx`: add nav item `{ id: 'funding-rounds', icon: '🏦', label: 'Funding Rounds' }` under Main section
- `client/src/services/reservationService.js`: NEW — all API calls for funding rounds and reservations
- `client/src/components/FundingRoundDashboard.jsx`: NEW — dashboard component
- `client/src/components/ReservationWizard.jsx`: NEW — 5-step wizard shell
- `client/src/components/wizard/Step1Institution.jsx`: NEW
- `client/src/components/wizard/Step2ProjectDetails.jsx`: NEW
- `client/src/components/wizard/Step3Financing.jsx`: NEW
- `client/src/components/wizard/Step4Compliance.jsx`: NEW
- `client/src/components/wizard/Step5Review.jsx`: NEW

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Frontend services — reservation & funding round API service | `client/src/services/reservationService.js` | completed | — |
| T-002 | Frontend UI — FundingRoundDashboard, 5-step ReservationWizard (all steps), CSS, App.jsx + Sidebar wiring | `client/src/components/FundingRoundDashboard.jsx`, `client/src/components/FundingRoundDashboard.css`, `client/src/components/ReservationWizard.jsx`, `client/src/components/ReservationWizard.css`, `client/src/components/wizard/Step1Institution.jsx`, `client/src/components/wizard/Step2ProjectDetails.jsx`, `client/src/components/wizard/Step3Financing.jsx`, `client/src/components/wizard/Step4Compliance.jsx`, `client/src/components/wizard/Step5Review.jsx`, `client/src/App.jsx`, `client/src/components/Sidebar.jsx` | completed | T-001 |
