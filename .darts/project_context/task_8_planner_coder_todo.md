# Planner-Coder Todo — 8
**Requirement:** Develop the REST API layer that interfaces between the React frontend and Core logic module.

Acceptance Criteria:
- Swagger/OpenAPI UI accessible at /swagger-ui.html
- API versioning implemented (e.g., /api/v1/...)
- Global exception handler returning consistent JSON error responses

Technical Hints: Use @RestController and @RequestMapping. Use MapStruct for DTO-to-Entity mapping.

Dependencies: Task Enterprise Security Framework Integration

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `web/pom.xml`: spring-boot-starter-security, jjwt-api/impl/jackson, metadata, core deps
- `web/src/main/resources/application.properties`: server.port, datasource, jpa, flyway, jwt config
- `web/src/main/java/com/darts/web/security/SecurityConfig.java`: JWT filter chain, CORS, CSRF, STATELESS, antMatchers /api/v1/auth/** permitAll
- `web/src/main/java/com/darts/web/SetAsideApplication.java`: @SpringBootApplication(scanBasePackages="com.darts"), @EnableJpaAuditing
- `web/src/main/java/com/darts/web/controller/AuthController.java`: POST /api/v1/auth/login, POST /api/v1/auth/register
- `web/src/main/java/com/darts/web/controller/SetAsideApplicationController.java`: GET/POST/PUT/DELETE /api/v1/set-aside-applications/**

### Planned (add exactly these in T-001 and T-002)
- `web/pom.xml`: add springdoc-openapi-ui 1.7.0, mapstruct 1.5.5, mapstruct-processor (annotationProcessorPaths)
- `web/src/main/resources/application.properties`: add springdoc.api-docs.path, springdoc.swagger-ui.path, springdoc.swagger-ui.enabled
- `web/src/main/java/com/darts/web/exception/GlobalExceptionHandler.java`: new @RestControllerAdvice handling ApplicationException, ValidationException, ResourceNotFoundException, MethodArgumentNotValidException, generic Exception
- `web/src/main/java/com/darts/web/config/OpenApiConfig.java`: new @Configuration for SpringDoc OpenAPI bean
- `web/src/main/java/com/darts/web/mapper/SetAsideApplicationMapper.java`: new MapStruct @Mapper interface
- `web/src/main/java/com/darts/web/mapper/SetAsideAllocationMapper.java`: new MapStruct @Mapper interface
- `web/src/main/java/com/darts/web/security/SecurityConfig.java`: add /swagger-ui.html, /swagger-ui/**, /v3/api-docs/** to permitAll

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Backend: Swagger/OpenAPI config, MapStruct mappers, GlobalExceptionHandler + updated pom.xml | `web/pom.xml`, `web/src/main/java/com/darts/web/config/OpenApiConfig.java`, `web/src/main/java/com/darts/web/mapper/SetAsideApplicationMapper.java`, `web/src/main/java/com/darts/web/mapper/SetAsideAllocationMapper.java`, `web/src/main/java/com/darts/web/exception/GlobalExceptionHandler.java` | completed | — |
| T-002 | Entry points: SecurityConfig (permit Swagger URLs) + application.properties (springdoc config) | `web/src/main/java/com/darts/web/security/SecurityConfig.java`, `web/src/main/resources/application.properties` | completed | T-001 |
