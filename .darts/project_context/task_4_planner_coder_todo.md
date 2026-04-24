# Planner-Coder Todo — 4
**Requirement:** Configure PostgreSQL connectivity and define the persistent domain model within the core business logic module.

Acceptance Criteria:
- PostgreSQL driver and Spring Data JPA dependencies added to Core module
- Entity classes created with appropriate JPA annotations
- Database connection properties configured for PostgreSQL

Technical Hints: Use Liquibase or Flyway for database migrations within the core module.

Dependencies: Task Metadata and Common Utilities Module

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `core/build.gradle`: `implementation project(':metadata')`, `implementation 'org.springframework.boot:spring-boot-starter-data-jpa'`, `runtimeOnly 'org.postgresql:postgresql'`
- `web/src/main/resources/application.properties`: `spring.application.name`, `server.port`, `spring.datasource.*`, `spring.jpa.*`
- `web/src/main/java/com/darts/web/SetAsideApplication.java`: `@SpringBootApplication(scanBasePackages = "com.darts")`

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `core/build.gradle`: add `implementation 'org.flywaydb:flyway-core'`, `implementation 'org.flywaydb:flyway-database-postgresql'`
- `web/src/main/resources/application.properties`: add `spring.flyway.*`, `spring.jpa.hibernate.ddl-auto=validate`
- `core/src/main/java/com/darts/core/domain/`: add entity classes `SetAsideApplication.java`, `SetAsideAllocation.java`, `AuditableEntity.java`
- `core/src/main/java/com/darts/core/repository/`: add `SetAsideApplicationRepository.java`, `SetAsideAllocationRepository.java`
- `core/src/main/resources/db/migration/`: add `V1__create_set_aside_schema.sql`

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Core module: entity classes, repositories, Flyway migration SQL, updated build.gradle | `core/build.gradle`, `core/src/main/java/com/darts/core/domain/AuditableEntity.java`, `core/src/main/java/com/darts/core/domain/SetAsideApplication.java`, `core/src/main/java/com/darts/core/domain/SetAsideAllocation.java`, `core/src/main/java/com/darts/core/repository/SetAsideApplicationRepository.java`, `core/src/main/java/com/darts/core/repository/SetAsideAllocationRepository.java`, `core/src/main/resources/db/migration/V1__create_set_aside_schema.sql` | completed | — |
| T-002 | Web module: update application.properties to enable Flyway, switch ddl-auto to validate | `web/src/main/resources/application.properties` | completed | T-001 |
