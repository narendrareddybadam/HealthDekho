# HealthDekho automated test folder

## Copy instructions
Copy the `src/test` directory from this package into the root of your existing `healthdekho-backend` project. If `src/test` already exists, merge the files and allow same-named files to be replaced only after backing up your existing test folder.

Expected destination:
`healthdekho-backend/src/test/java/com/healthdekho/...`

Do not copy this package over `src/main`.

## What is included
- Existing service tests from the supplied augmented test set.
- Additional tests for `PolicyPreviewService`, `PolicyNumberGenerator`, `JwtTokenService`, `PremiumPaymentScheduleService` and `RecommendationChatService`.
- Direct controller unit tests for the non-customer controllers: authentication, product discovery, policy registration/search, payment schedule/history/processing, recommendations/chat and policy search/suggestions.
- Tests are written against the main Java source tree from the supplied HealthDekho ZIP.

## Important coverage limits
This is a ready-to-copy test-source package, not a certification that every test compiles or passes in your current working tree. The runtime available while preparing this package did not include Maven, so a Maven compile/test run could not be performed here. Run the commands below on your project before relying on it.

Repository integration tests are intentionally not fabricated. The project POM has no embedded test database or Testcontainers dependency, and the repository contains PostgreSQL-specific sequence/locking behavior. Repository tests must run against an isolated PostgreSQL test database (or approved Testcontainers setup), not against a developer's production database.

Customer profile/dashboard service and controller tests are omitted in accordance with the earlier instruction to skip the Customer module. If that instruction is no longer applicable, those tests should be added as a separate approved scope.

Payment boundary expectations that depend on PRD open questions OQ-06 through OQ-10 must not be treated as settled business rules. The current source implementation is tested where deterministic; unresolved boundary/allocation semantics require owner decisions.

## Run tests
From `healthdekho-backend` in PowerShell:

Run the complete suite:
```powershell
.\mvnw.cmd clean test
```

Run one test class:
```powershell
.\mvnw.cmd -Dtest=PolicyPreviewServiceTest test
```

If a test fails:
1. Copy the complete Maven error output.
2. Do not change production code just to make a test pass until we compare the assertion with the assessment and PRD.
3. Fix the test or source only after identifying which behavior is authoritative.

## Test type note
The controller tests in this package call controller methods directly. They verify principal-to-service wiring and response status/body, but they are not full HTTP/MockMvc tests. HTTP serialization, Bean Validation, Spring Security filters, exception mapping and CORS still require the API/security integration stage.
