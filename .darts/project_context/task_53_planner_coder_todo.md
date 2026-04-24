# Planner-Coder Todo — 53
**Requirement:** Navigation as should be like this and layout make it  similar to this.

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- client/src/App.jsx: AppProvider, ThemeProvider, AppShell, renderView
- client/src/components/Navbar.jsx: VIEW_LABELS, export default function Navbar

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- client/src/components/Navbar.jsx: redesign to match provided layout (dark blue top bar, white nav bar below it)
- client/src/App.jsx: adjust layout to handle new Navbar structure if needed
- client/src/components/FundingRoundPage.jsx: update layout to match "Funding Round Overview" wireframe
- client/src/App.css: update styles for the new navigation and layout

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Update CSS for new layout and navigation | client/src/App.css, client/src/components/FundingRoundPage.css | pending | — |
| T-002 | Redesign Navbar component | client/src/components/Navbar.jsx | pending | T-001 |
| T-003 | Update FundingRoundPage layout | client/src/components/FundingRoundPage.jsx | pending | T-001 |
| T-004 | Finalize App.jsx wiring | client/src/App.jsx | pending | T-002, T-003 |
