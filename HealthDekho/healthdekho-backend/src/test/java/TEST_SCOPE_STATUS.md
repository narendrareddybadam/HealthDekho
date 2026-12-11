# Test package scope status

| Area | Included in this package | Status |
|---|---|---|
| Existing service test suite | 22 classes | Included; must be rerun locally |
| Additional missing service tests | 5 classes | Added; must be compiled and rerun locally |
| Non-customer controller unit tests | 11 classes | Added; direct invocation only |
| Customer dashboard/profile services and controllers | 4 classes | Intentionally skipped per earlier user instruction |
| Repository integration tests | 7 repositories | Not included; PostgreSQL test database setup required |
| HTTP/MockMvc controller tests | All controllers | Not included in this first copy package |
| Security filter/JWT endpoint integration | Cross-cutting | Existing service tests may cover some logic; full MockMvc security coverage remains |
| Frontend component tests | React pages | Not included; frontend test framework setup and API mocking needed |
| Full end-to-end workflow tests | FR-1 to FR-5 | Not included; require test DB and configured test application context |

**Do not interpret "included" as "passed".** Run `.\mvnw.cmd clean test` after copying. Report failures before modifying source code.
