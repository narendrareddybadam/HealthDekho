#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

if ! command -v docker >/dev/null 2>&1; then
  echo "ERROR: Docker is required. Install Docker Desktop/Engine and Docker Compose, then rerun this script." >&2
  exit 2
fi

if ! docker compose version >/dev/null 2>&1; then
  echo "ERROR: Docker Compose v2 is required (docker compose)." >&2
  exit 2
fi

cleanup() {
  if [[ "${KEEP_RDS_TEST_DB:-0}" != "1" ]]; then
    docker compose -f docker-compose.rds-test.yml down -v >/dev/null 2>&1 || true
  fi
}
trap cleanup EXIT

docker compose -f docker-compose.rds-test.yml up -d --wait

docker compose -f docker-compose.rds-test.yml exec -T healthdekho-rds-test \
  psql -v ON_ERROR_STOP=1 -U hdk_test -d healthdekho_rds_test \
  < scripts/rds-postgres-smoke-test.sql

echo "PASS: trainer schema and seed-data smoke test completed on disposable local PostgreSQL."
if [[ "${KEEP_RDS_TEST_DB:-0}" == "1" ]]; then
  echo "KEEP_RDS_TEST_DB=1: database container/volume retained. Stop with: docker compose -f docker-compose.rds-test.yml down -v"
fi
