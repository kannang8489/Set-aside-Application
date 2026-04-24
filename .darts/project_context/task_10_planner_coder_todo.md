# Planner-Coder Todo — 10
**Requirement:** Implement centralized logging and application monitoring using Spring Boot Actuator.

Acceptance Criteria:
- Centralized logging configuration (Logback/Log4j2)
- Custom health indicators for database and external services

Technical Hints: Configure different profiles (dev, prod) for logging levels.

Dependencies: Task Multi-Module Project Initialization

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `web/pom.xml`: spring-boot-starter-security, jjwt-api/impl/jackson, springdoc-openapi-ui, mapstruct
- `web/src/main/resources/application.properties`: server, datasource, jpa, flyway, jwt, springdoc config
- `web/src/main/java/com/darts/web/security/SecurityConfig.java`: antMatchers for /api/v1/auth/**, swagger paths
- `pom.xml`: spring-boot-starter-data-jpa, spring-boot-starter-web, spring-boot-starter-test, postgresql

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `web/pom.xml`: add spring-boot-starter-actuator dependency
- `pom.xml`: add spring-boot-starter-actuator dependency
- `web/src/main/resources/application.properties`: add actuator, logging config
- `web/src/main/resources/application-dev.properties`: dev profile logging config (new file)
- `web/src/main/resources/application-prod.properties`: prod profile logging config (new file)
- `web/src/main/resources/logback-spring.xml`: Logback centralized config with dev/prod profiles (new file)
- `web/src/main/java/com/darts/web/health/DatabaseHealthIndicator.java`: custom DB health indicator (new file)
- `web/src/main/java/com/darts/web/health/ExternalServiceHealthIndicator.java`: custom external service health indicator (new file)
- `web/src/main/java/com/darts/web/security/SecurityConfig.java`: add antMatchers for /actuator/health/** permitAll

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Backend health indicators + updated pom.xml with actuator dependency | `web/pom.xml`, `pom.xml`, `web/src/main/java/com/darts/web/health/DatabaseHealthIndicator.java`, `web/src/main/java/com/darts/web/health/ExternalServiceHealthIndicator.java` | completed | — |
| T-002 | Logging config + application properties (base, dev, prod profiles) + security wiring | `web/src/main/resources/logback-spring.xml`, `web/src/main/resources/application.properties`, `web/src/main/resources/application-dev.properties`, `web/src/main/resources/application-prod.properties`, `web/src/main/java/com/darts/web/security/SecurityConfig.java` | completed | T-001 |
