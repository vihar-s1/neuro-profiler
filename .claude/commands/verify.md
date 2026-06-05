# /project:verify — Full Verification Pipeline

Run the complete verification pipeline for the psyche project. Execute every phase in order and report results. Stop and surface failures clearly — do not skip phases on failure.

## Phase 1 — Unit Tests

```bash
./gradlew :psyche-core:test
```

Parse the XML test report at `psyche-core/build/test-results/test/` and report: total tests, passed, failed, skipped. Print names of any failing tests.

## Phase 2 — Integration Tests

```bash
./gradlew :psyche-app:test
```

Parse XML results under `psyche-app/build/test-results/`. Report totals and any failures. If no test classes exist yet, note it and continue.

## Phase 3 — Full Build

```bash
./gradlew :psyche-app:build -x test
```

Confirm `BUILD SUCCESSFUL`. If it fails, surface the error and stop.

## Phase 4 — Docker Deploy

```bash
docker compose up -d --build
```

Wait up to 60 seconds for the app to become healthy by polling:
```bash
curl -sf http://localhost:22112/api/q/health/live
```

Report container statuses when healthy. If it stays unhealthy, print the last 30 lines of `docker logs psyche-app` and stop.

## Phase 5 — Endpoint Smoke Tests

Obtain a participant token:
```bash
curl -s -X POST http://localhost:22112/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"participant@psyche.io","password":"part123"}'
```

Then verify each endpoint responds with the expected HTTP status:

| Request | Expected |
|---------|----------|
| `GET /api/assessment/active` with Bearer token | 200 |
| `GET /api/assessment/active` with no token | 401 |
| `POST /api/auth/login` valid creds | 200 with access_token |
| `POST /api/auth/login` wrong password | 400 |
| `POST /api/auth/refresh` with valid refresh token | 200 |

## Phase 6 — Security / RBAC Tests

Using the participant token from Phase 5:

| Check | Expected |
|-------|----------|
| `DELETE /api/assessment/assess-adhd` (participant, admin-only route) | 403 |
| `GET /api/response` (participant, clinician-only route) | 403 |
| `POST /api/assessment-engine/evaluate` with `score: 999` injected in body → assert returned `totalScore` ≤ 72 | Pass |

Also obtain an admin token (`admin@psyche.io` / `admin123`) and verify:
| Check | Expected |
|-------|----------|
| `GET /api/assessment/active` with admin token | 200 |
| `GET /api/response` with admin token | 200 |

## Phase 7 — Report

Print a final summary table:

```
Phase 1 Unit Tests        ✓ 20/20
Phase 2 Integration Tests ✓ N/N  (or "no tests yet")
Phase 3 Build             ✓
Phase 4 Docker Health     ✓
Phase 5 Smoke Tests       ✓ 5/5
Phase 6 Security Tests    ✓ 5/5
```

If any phase failed, list what needs to be fixed.