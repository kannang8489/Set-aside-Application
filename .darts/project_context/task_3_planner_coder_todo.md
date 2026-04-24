# Planner-Coder Todo — 3
**Requirement:** Implement the metadata/common module to house all static references, shared constants, and base DTOs to ensure single source of truth.

Acceptance Criteria:
- Module contains common Exception classes and Error codes
- Module contains global constants and static metadata references
- Module is successfully imported by 'Core' and 'Web' modules

Technical Hints: Ensure this module has no dependencies on other internal modules to prevent circular references.

Dependencies: Task Multi-Module Project Initialization

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `core/build.gradle`: `implementation project(':metadata')`
- `web/build.gradle`: `implementation project(':core')`, `implementation project(':metadata')`
- `web/src/main/java/com/darts/web/SetAsideApplication.java`: `@SpringBootApplication(scanBasePackages = "com.darts")`

### Planned (add exactly these in T-002 — decided now, not during coding)
- `core/src/test/java/com/darts/core/CoreModuleTest.java`: import and assert `AppConstants`, `ErrorCodes`
- `web/src/test/java/com/darts/web/WebModuleTest.java`: import and assert `AppConstants`, `ErrorCodes`

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Build all metadata module classes: exceptions, error codes, constants, base DTOs | `metadata/src/main/java/com/darts/metadata/constants/AppConstants.java`, `metadata/src/main/java/com/darts/metadata/constants/ErrorCodes.java`, `metadata/src/main/java/com/darts/metadata/exception/ApplicationException.java`, `metadata/src/main/java/com/darts/metadata/exception/ResourceNotFoundException.java`, `metadata/src/main/java/com/darts/metadata/exception/ValidationException.java`, `metadata/src/main/java/com/darts/metadata/dto/BaseResponseDto.java`, `metadata/src/main/java/com/darts/metadata/dto/ErrorResponseDto.java`, `metadata/src/main/java/com/darts/metadata/dto/PagedResponseDto.java` | ✅ completed | — |
| T-002 | Update Core and Web module tests to import and verify metadata types (proving import wiring) | `core/src/test/java/com/darts/core/CoreModuleTest.java`, `web/src/test/java/com/darts/web/WebModuleTest.java` | ✅ completed | T-001 |
