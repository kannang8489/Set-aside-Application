# Planner-Coder Todo — 5
**Requirement:** Implement the core business logic layer including services and repositories. This layer should be independent of the web/view layer.

Acceptance Criteria:
- Service interfaces and implementations separated for loose coupling
- Transaction management (@Transactional) applied to service methods
- Unit tests for service logic using Mockito

Technical Hints: Follow the Hexagonal or Clean Architecture principles to keep logic decoupled from external frameworks.

Dependencies: Task PostgreSQL Schema and JPA Entity Mapping

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `core/build.gradle`: implementation project(':metadata'), spring-boot-starter-data-jpa, runtimeOnly postgresql, flyway-core, flyway-database-postgresql
- `web/src/main/java/com/darts/web/SetAsideApplication.java`: @SpringBootApplication(scanBasePackages = "com.darts")
- `core/src/main/java/com/darts/core/repository/SetAsideApplicationRepository.java`: JpaRepository<SetAsideApplication, Long>
- `core/src/main/java/com/darts/core/repository/SetAsideAllocationRepository.java`: JpaRepository<SetAsideAllocation, Long>

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `core/src/main/java/com/darts/core/service/SetAsideApplicationService.java`: add service interface
- `core/src/main/java/com/darts/core/service/SetAsideAllocationService.java`: add allocation service interface
- `core/src/main/java/com/darts/core/service/impl/SetAsideApplicationServiceImpl.java`: add @Service @Transactional implementation
- `core/src/main/java/com/darts/core/service/impl/SetAsideAllocationServiceImpl.java`: add @Service @Transactional implementation
- `core/src/test/java/com/darts/core/service/SetAsideApplicationServiceTest.java`: add Mockito unit tests
- `core/src/test/java/com/darts/core/service/SetAsideAllocationServiceTest.java`: add Mockito unit tests

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Service interfaces + @Transactional implementations for SetAsideApplication and SetAsideAllocation | `core/src/main/java/com/darts/core/service/SetAsideApplicationService.java`, `core/src/main/java/com/darts/core/service/SetAsideAllocationService.java`, `core/src/main/java/com/darts/core/service/impl/SetAsideApplicationServiceImpl.java`, `core/src/main/java/com/darts/core/service/impl/SetAsideAllocationServiceImpl.java` | completed ✅ | — |
| T-002 | Mockito unit tests for both services | `core/src/test/java/com/darts/core/service/SetAsideApplicationServiceTest.java`, `core/src/test/java/com/darts/core/service/SetAsideAllocationServiceTest.java` | completed ✅ | T-001 |
