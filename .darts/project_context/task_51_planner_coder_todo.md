# Planner-Coder Todo — 51
**Requirement:** remove the left side bar from the dashboard i don't need it. from the entiar application. 

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- client/src/App.jsx: Sidebar component imported and used in AppShell
- client/src/App.css: .sidebar, .main-content (margin-left), .app-main (margin-left) styles

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- client/src/App.jsx: remove Sidebar import and usage
- client/src/App.css: set .main-content and .app-main margin-left to 0, or remove them

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Remove Sidebar from App.jsx and update App.css layout | client/src/App.jsx, client/src/App.css | completed | — |
| T-002 | Update Navbar for navigation | client/src/components/Navbar.jsx | completed | T-001 |
| T-003 | Delete Sidebar component file | client/src/components/Sidebar.jsx | completed | T-002 |
