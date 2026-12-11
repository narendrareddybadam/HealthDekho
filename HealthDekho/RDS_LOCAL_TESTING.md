# HealthDekho – local PostgreSQL/RDS schema verification

This harness tests the trainer's exact schema and seed data in a disposable PostgreSQL 16 container. It does not connect to AWS and must never be configured with shared/production RDS credentials.

## Prerequisites

- Docker Desktop or Docker Engine
- Docker Compose v2 (`docker compose`)

## Run the schema smoke test

From the project root:

```bash
./scripts/run-rds-local-smoke-test.sh
```

The script starts an isolated database on `localhost:55432`, initializes it from the exact trainer SQL files, checks the seven-table count, sample customer/product/policy/payment counts, the unique payment transaction-reference constraint, and installment accounting. It removes the container and its volume when finished.

To retain the local database for manual inspection:

```bash
KEEP_RDS_TEST_DB=1 ./scripts/run-rds-local-smoke-test.sh
```

Connect with `psql` using host `localhost`, port `55432`, database `healthdekho_rds_test`, user `hdk_test`, and the local-only password `local_test_only_change_me` (or the value supplied through `HDK_TEST_DB_PASSWORD`). Stop and remove it with:

```bash
docker compose -f docker-compose.rds-test.yml down -v
```

## Run the backend against this disposable database

Use the project's `prod` profile and set the database URL to `jdbc:postgresql://localhost:55432/healthdekho_rds_test`, plus non-production test values for `DB_USERNAME`, `DB_PASSWORD`, `HEALTHDEKHO_JWT_SECRET`, `INSURANCE_ADMIN_PASSWORD`, `FRONTEND_URL`, and `BEDROCK_CONVERSE_MODEL`. Do not put real secrets in shell history or commit them. Bedrock-backed recommendation calls additionally require valid AWS credentials/permissions and should be tested separately from database connectivity.

The smoke test proves that PostgreSQL accepts the trainer DDL and seed script and that key seeded invariants hold. It does not by itself prove all JPA mappings or complete API workflows. The next verification layer is Hibernate schema validation and API integration tests against this local database.
