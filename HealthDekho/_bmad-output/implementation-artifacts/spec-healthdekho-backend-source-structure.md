---
title: 'HealthDekho backend source structure'
type: 'chore'
created: '2026-11-25'
status: 'done'
route: 'oneshot'
review_loop_iteration: 0
context:
  - '{project-root}/_bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-SPINE.md'
  - '{project-root}/_bmad-output/planning-artifacts/architecture/architecture-HealthDekho-2026-11-25/ARCHITECTURE-DESIGN.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** The generated backend uses the wrong Java package and has no approved capability package structure.

**Approach:** Migrate the application and context-load test to `com.healthdekho` and create only the approved package directories. Preserve the existing Maven dependencies and versions.

**Boundaries:** Do not implement functionality, endpoints, entities, repositories, DTOs, authentication, PostgreSQL connectivity, Spring AI dependencies, or additional tables. Do not modify the PRD, architecture, epics, or existing implementation plan. Do not rename the backend folder.

</frozen-after-approval>

## Implementation Notes

- The backend is a generated Maven scaffold with Java 21 and Spring Boot 3.5.7 already configured.
- The project directory is not a Git repository. Added package documentation to the requested empty packages so the structure is retained when versioned, without adding placeholder feature classes.
- Migrated the application and context-load test to `com.healthdekho`; removed the empty legacy test package directory.
- Updated `HELP.md` to remove obsolete generated package/POM notes and align Spring Boot references with 3.5.7.
- The original smoke test failed because it attempted to configure a datasource before PostgreSQL configuration is in scope. Excluded datasource/JPA auto-configuration in the test context only; the application remains unchanged.
- Spring AI remains deferred until the exact version and provider are approved; the AI package is only a documented boundary.
- `pom.xml` was not modified; Spring AI remains absent and all existing dependencies/versions were preserved.
- `mvn clean test` from `C:\HealthDekho\healthdekho-backend` passes: 1 test, 0 failures, 0 errors.

## Review Triage Log

- **Patched:** Removed the empty legacy test package directory; the old main package path is absent.
- **Patched:** Added package documentation to all 41 empty package directories so the requested structure is retained when versioned.
- **False:** Package structure is directly specified by the user's request; no additional package list is needed to audit it.
- **False:** The exact requested repository groups omit auth/search repositories; shared repositories serve cross-capability queries, and adding groups would diverge from the approved tree.
- **False:** The context test excludes datasource/JPA only because database configuration is explicitly out of scope; it does not claim to verify persistence.
- **Patched:** Removed the obsolete Maven parent override claim from `HELP.md`.
- **False:** General Spring guide links do not select or implement an authentication mechanism.
- **Patched:** Recorded the passing Maven test and confirmed `pom.xml` was not modified.
- **Patched:** Recorded the Spring AI version/provider approval gate; no dependency was added.
