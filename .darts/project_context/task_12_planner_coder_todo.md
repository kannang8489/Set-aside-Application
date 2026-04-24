# Planner-Coder Todo — 12
**Requirement:** Implement a theme switching mechanism in the React frontend.

Acceptance Criteria:
- Support for light and dark modes via CSS variables or ThemeProvider

Technical Hints: Styled Components or Tailwind CSS modules work well for this.

Dependencies: Task Reusable React Component Architecture

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `client/src/main.jsx`: imports design-tokens.css, index.css, App, AppProvider; renders StrictMode > AppProvider > App
- `client/src/context/AppContext.jsx`: theme state ('dark'), TOGGLE_THEME reducer, toggleTheme action
- `client/src/context/index.js`: exports AppProvider, useAppState, useAppActions
- `client/src/components/atoms/index.js`: exports Button, Input, Card
- `client/src/App.jsx`: imports useAppState, useAppActions, Button, Card, auth pages, ApplicationDashboard

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `client/src/context/index.js`: add export `useTheme` from `./ThemeContext.jsx`
- `client/src/main.jsx`: add `ThemeProvider` wrapper around `App`
- `client/src/components/atoms/index.js`: add export `ThemeToggle` from `./ThemeToggle.jsx`
- `client/src/App.jsx`: add `ThemeToggle` import + render in user bar

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Theme context, CSS variables for light/dark, ThemeToggle atom | `client/src/context/ThemeContext.jsx`, `client/src/styles/design-tokens.css`, `client/src/components/atoms/ThemeToggle.jsx`, `client/src/components/atoms/ThemeToggle.css` | completed | — |
| T-002 | Wire ThemeProvider into entry points + App UI | `client/src/main.jsx`, `client/src/context/index.js`, `client/src/components/atoms/index.js`, `client/src/App.jsx` | completed | T-001 |
