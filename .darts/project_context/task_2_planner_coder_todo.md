# Planner-Coder Todo — 2
**Requirement:** Establish the multi-module Gradle project structure including a root project and placeholders for metadata, core, web, and build-logic modules.

Acceptance Criteria:
- Root build.gradle configured with subprojects block
- Common version properties defined in gradle.properties or a dedicated build-logic module
- Successful 'gradle build' from root directory

Technical Hints: Use 'include' in settings.gradle. Consider using 'buildSrc' or a custom 'gradle-plugins' module for shared build logic.

---

## Wiring Manifest

### Existing (preserve every line when modifying these files)
- `pom.xml`: Maven build, groupId=com.darts, artifactId=project, Spring Boot 4.0.3, Java 21, PostgreSQL, JPA, WebMVC
- `src/main/resources/application.properties`: spring.application.name=project, server.port, datasource, jpa config
- `client/package.json`: Vite + React 19 frontend, dev/build/lint/preview scripts
- `.gitignore`: Maven target/, client/node_modules, client/dist, IDE files

### Planned (add exactly these in STEP 3 — decided now, not during coding)
- `settings.gradle`: root project name=set-aside-application; include metadata, core, web, build-logic
- `build.gradle`: root build with subprojects block applying java + common config
- `gradle.properties`: shared version properties (group, version, java version, Spring Boot, etc.)
- `buildSrc/build.gradle`: buildSrc module enabling shared build-logic convention plugin
- `buildSrc/src/main/groovy/com/darts/conventions/java-conventions.gradle`: convention plugin for Java submodules
- `metadata/build.gradle`: placeholder submodule
- `metadata/src/main/java/com/darts/metadata/.gitkeep`: placeholder source
- `core/build.gradle`: placeholder submodule depending on metadata
- `core/src/main/java/com/darts/core/.gitkeep`: placeholder source
- `web/build.gradle`: placeholder submodule depending on core (Spring Boot web + JPA)
- `web/src/main/java/com/darts/web/.gitkeep`: placeholder source
- `web/src/main/resources/application.properties`: migrated app config
- `build-logic/build.gradle`: placeholder build-logic submodule (documentation of custom tasks)
- `build-logic/src/main/groovy/.gitkeep`: placeholder source

---

## All Tasks

| ID | Task | Files | Status | Depends On |
|---|---|---|---|---|
| T-001 | Root Gradle scaffold — settings, root build, gradle.properties, Gradle wrapper stubs | `settings.gradle`, `build.gradle`, `gradle.properties`, `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties` | completed | — |
| T-002 | buildSrc convention plugin — shared Java conventions for all submodules | `buildSrc/build.gradle`, `buildSrc/settings.gradle`, `buildSrc/src/main/groovy/com/darts/conventions/java-conventions.gradle` | completed | T-001 |
| T-003 | Submodule placeholders — metadata, core, web, build-logic each with build.gradle and source stubs | `metadata/build.gradle`, `metadata/src/main/java/com/darts/metadata/package-info.java`, `core/build.gradle`, `core/src/main/java/com/darts/core/package-info.java`, `web/build.gradle`, `web/src/main/java/com/darts/web/package-info.java`, `web/src/main/resources/application.properties`, `build-logic/build.gradle`, `build-logic/src/main/groovy/com/darts/buildlogic/package-info.java` | completed | T-002 |
