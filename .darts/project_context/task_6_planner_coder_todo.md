# Planner-Coder Todo — 6
**Requirement:** Integrate Spring Security to protect API endpoints and manage user authentication and authorization.

Acceptance Criteria:
- Spring Security configured with JWT or Session-based auth
- Endpoints secured based on roles/authorities
- Password hashing implemented using BCrypt

Technical Hints: Use SecurityFilterChain bean configuration. Store user credentials in PostgreSQL.

Dependencies: Task Core Business Logic Implementation

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `web/build.gradle`: spring-boot-starter-web, spring-boot-starter-data-jpa, postgresql, spring-boot-starter-test
- `web/src/main/resources/application.properties`: datasource, jpa, flyway config
- `web/src/main/java/com/darts/web/SetAsideApplication.java`: @SpringBootApplication(scanBasePackages="com.darts"), main()
- `src/main/java/com/darts/project/config/WebConfig.java`: CORS registry for http://localhost:5173
- `client/src/App.jsx`: fetch /api/ and /api/test
- `client/src/main.jsx`: StrictMode + App root render
- `client/package.json`: react, react-dom, vite deps

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `web/build.gradle`: add spring-boot-starter-security, jjwt-api, jjwt-impl, jjwt-jackson
- `web/src/main/resources/application.properties`: add app.jwt.secret, app.jwt.expiration-ms
- `core/src/main/java/com/darts/core/domain/AppUser.java`: new User entity mapped to app_users table
- `core/src/main/java/com/darts/core/domain/Role.java`: new Role entity mapped to roles table
- `core/src/main/java/com/darts/core/repository/AppUserRepository.java`: Spring Data repo for AppUser
- `core/src/main/java/com/darts/core/repository/RoleRepository.java`: Spring Data repo for Role
- `web/src/main/java/com/darts/web/security/JwtTokenProvider.java`: JWT create/validate utility
- `web/src/main/java/com/darts/web/security/JwtAuthenticationFilter.java`: OncePerRequestFilter
- `web/src/main/java/com/darts/web/security/UserDetailsServiceImpl.java`: UserDetailsService impl
- `web/src/main/java/com/darts/web/security/SecurityConfig.java`: SecurityFilterChain bean, BCryptPasswordEncoder, role-based access
- `web/src/main/java/com/darts/web/dto/LoginRequest.java`: login request DTO
- `web/src/main/java/com/darts/web/dto/LoginResponse.java`: JWT token response DTO
- `web/src/main/java/com/darts/web/dto/RegisterRequest.java`: register request DTO
- `web/src/main/java/com/darts/web/controller/AuthController.java`: /api/v1/auth/login, /api/v1/auth/register
- `core/src/main/resources/db/migration/V2__create_auth_schema.sql`: users + roles + join table DDL
- `client/src/services/authService.js`: login/register API calls
- `client/src/components/LoginPage.jsx`: login form component
- `client/src/components/RegisterPage.jsx`: register form component
- `client/src/App.jsx`: update to include auth routes/pages

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Backend — Security domain model, repositories, JWT infrastructure, security config, auth controller, DB migration | `core/src/main/java/com/darts/core/domain/AppUser.java`, `core/src/main/java/com/darts/core/domain/Role.java`, `core/src/main/java/com/darts/core/repository/AppUserRepository.java`, `core/src/main/java/com/darts/core/repository/RoleRepository.java`, `web/src/main/java/com/darts/web/security/JwtTokenProvider.java`, `web/src/main/java/com/darts/web/security/JwtAuthenticationFilter.java`, `web/src/main/java/com/darts/web/security/UserDetailsServiceImpl.java`, `web/src/main/java/com/darts/web/security/SecurityConfig.java`, `web/src/main/java/com/darts/web/dto/LoginRequest.java`, `web/src/main/java/com/darts/web/dto/LoginResponse.java`, `web/src/main/java/com/darts/web/dto/RegisterRequest.java`, `web/src/main/java/com/darts/web/controller/AuthController.java`, `core/src/main/resources/db/migration/V2__create_auth_schema.sql` | completed | — |
| T-002 | Entry points — Update web/build.gradle with security deps, update application.properties with JWT config, update SetAsideApplication.java with @EnableJpaAuditing | `web/build.gradle`, `web/src/main/resources/application.properties`, `web/src/main/java/com/darts/web/SetAsideApplication.java` | completed | T-001 |
| T-003 | Frontend UI — Auth service, Login/Register components, updated App.jsx with auth flow | `client/src/services/authService.js`, `client/src/components/LoginPage.jsx`, `client/src/components/RegisterPage.jsx`, `client/src/App.jsx`, `client/src/App.css` | completed | T-002 |
