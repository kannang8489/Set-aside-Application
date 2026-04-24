# Planner-Coder Todo — 7
**Requirement:** Build the frontend using ReactJS, focusing on highly reusable components and a clean separation from the backend API.

Acceptance Criteria:
- React application initialized within the web module
- Reusable Atomic components created (Button, Input, Card)
- Context API or Redux used for global state management

Technical Hints: Use functional components and hooks. Implement a consistent design system (e.g., Tailwind or MUI).

Dependencies: Task Enterprise Security Framework Integration

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `client/src/main.jsx`: StrictMode, createRoot, imports App and index.css
- `client/src/App.jsx`: imports LoginPage, RegisterPage, ApplicationDashboard, authService; VIEW state machine; home/login/register routing
- `client/src/services/authService.js`: getToken, getUser, isAuthenticated, hasRole, authHeader, clearAuth, login, register, logout
- `client/src/services/applicationService.js`: getApplicationsByMember, createApplication, submitApplication, updateApplication, deleteApplication, addAllocation, removeAllocation

### Planned (add exactly these in T-002)
- `client/src/main.jsx`: wrap App in AppProvider (global Context)
- `client/src/App.jsx`: import and use atomic Button, Input, Card components; replace raw HTML elements with atomic components
- `client/src/components/LoginPage.jsx`: refactor to use atomic Button, Input, Card
- `client/src/components/RegisterPage.jsx`: refactor to use atomic Button, Input, Card
- `client/src/components/ApplicationDashboard.jsx`: refactor to use atomic Button, Card

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Atomic components + Context state management | `client/src/components/atoms/Button.jsx`, `client/src/components/atoms/Input.jsx`, `client/src/components/atoms/Card.jsx`, `client/src/components/atoms/index.js`, `client/src/context/AppContext.jsx`, `client/src/context/index.js`, `client/src/styles/design-tokens.css` | completed | — |
| T-002 | Wire providers + refactor existing pages to use atoms | `client/src/main.jsx`, `client/src/App.jsx`, `client/src/components/LoginPage.jsx`, `client/src/components/RegisterPage.jsx`, `client/src/components/ApplicationDashboard.jsx` | completed | T-001 |
