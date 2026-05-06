# Psyche — Security & Architecture Audit
**Date:** 2026-05-04  
**Scope:** Full codebase walkthrough (39 Java files, 3 SQL migrations, 7 scoring configs, application.yaml)  
**Purpose:** Remediation roadmap before production deployment

---

## Severity Key

| Level | Meaning |
|---|---|
| **P0 — Critical** | Actively exploitable now. Blocks production. Fix before anything else. |
| **P1 — High** | Serious risk with moderate effort to exploit. Fix in Sprint 1. |
| **P2 — Medium** | Real bugs or data quality problems. Fix in Sprint 2. |
| **P3 — Low** | Technical debt, correctness issues, code smell. Fix opportunistically. |

---

## P0 — Critical (Fix Before Any Deployment)

---

### P0-1 · Zero Authentication on All Endpoints
**Files:** All 6 REST API classes (`AssessmentRestAPI`, `AssessmentResultRestAPI`, `QuestionRestAPI`, `AnswerOptionRestAPI`, `ResponseRestAPI`, `AssessmentEngineRestAPI`)

Every endpoint is fully public. No JWT, no API key, no session — nothing.

**What an attacker can do right now:**
- Read every participant's mental health results: `GET /api/assessment-result/participant/{email}`
- Delete any assessment or result: `DELETE /api/assessment/{id}`
- Modify question text and scoring: `PUT /api/question/{id}`
- Flood evaluate endpoint with fabricated responses

**Fix:** Add Quarkus OIDC (`quarkus-oidc`) with a JWT bearer token flow. Use `@RolesAllowed` to distinguish:
- `ADMIN` — assessment authoring (POST/PUT/DELETE on assessment, question, answer-option)
- `PARTICIPANT` — submit and view own results only
- `CLINICIAN` — read all results for their assigned assessments

**Implementation path:**
1. Add `quarkus-oidc` and `quarkus-security` to `build.gradle`
2. Configure an OIDC provider (Keycloak, Auth0, or Cognito) in `application.yaml`
3. Annotate all REST classes with `@Authenticated` at minimum
4. Add `@RolesAllowed({"ADMIN"})` on write endpoints
5. Add participant ownership check: result's `participantEmail` must match token's `sub` claim

---

### P0-2 · Participant Health Data Fully Exposed Without Ownership Check
**File:** `AssessmentResultRestAPI.java` — `GET /assessment-result/participant/{email}`

Anyone who knows (or guesses) an email address gets the full assessment history for that person — scores, interpretation strings ("High likelihood of ADHD"), timestamps. No auth. No ownership verification.

**What an attacker can do:**
```bash
# Enumerate users
for email in $(cat common_emails.txt); do
  curl http://host/api/assessment-result/participant/$email
done
```
The `idx_assessment_result_email` index makes this fast.

**Fix:**
- After auth is in place, this endpoint must verify `email == jwt.sub` OR caller has `CLINICIAN`/`ADMIN` role
- Consider replacing the email path param with a token-derived identity lookup entirely — no user should ever pass their own email; it should come from the token

---

### P0-3 · Score Field is Fully Attacker-Controlled
**File:** `Response.java` — `Integer score = 0`  
**File:** `ConfigurableScoringEngine.java:69-71`

```java
int totalScore = responses.stream()
    .mapToInt(Response::getScore)  // blindly trusts client-submitted score
    .sum();
```

The client POSTs a list of `Response` objects and sets `score` themselves. The engine sums whatever is submitted. Submit `"score": 999` on all 18 ADHD questions and you manufacture a CRITICAL result. Submit `"score": -999` and you manufacture a MINIMAL result.

**The correct flow:** Client submits `selectedOptionId`. Server looks up `AnswerOption.scoreWeight` from the DB. Server computes the score. Client never touches the score field.

**Fix:**
- Remove `score` from the request body (or ignore it entirely)
- In `AssessmentEngine.evaluate()`, after receiving `responses`, resolve each `selectedOptionId` to its `AnswerOption.scoreWeight` server-side
- Compute `response.setScore(answerOption.getScoreWeight())` before passing to scoring engine
- This also validates that `selectedOptionId` is a real option for that question

---

### P0-4 · Hardcoded Default Credentials Committed to Git
**File:** `application.yaml:29-30`  
```yaml
username: ${POSTGRES_USERNAME:admin}
password: ${POSTGRES_PASSWORD:admin}
```
**File:** `docker-compose.yml`  
```yaml
POSTGRES_PASSWORD: admin
```

`admin/admin` is in git history. Secrets must never have hardcoded defaults in source.

**Fix:**
- Remove defaults from `application.yaml` — if the env var is missing the app should fail to start, not silently use `admin`
- Use a secrets manager (AWS Secrets Manager, Vault, K8s Secrets) for prod
- For local dev, use `.env` file (git-ignored) loaded by docker-compose
- Add `.env` to `.gitignore` and commit a `.env.example` with placeholder values

---

### P0-5 · False CRITICAL Diagnosis on Out-of-Bounds Score
**File:** `ConfigurableScoringEngine.java:84-87`

```java
} else {
    interpretation = "Score exceeds defined thresholds";
    severityLevel = "CRITICAL";
}
```

If `totalScore` exceeds the highest threshold's `maxScore` (e.g., PTSD's max threshold has `maxScore: 999`), the engine emits `"CRITICAL"`. Because P0-3 above lets clients inject arbitrary scores, this creates a trivial path to generating a medically dangerous false-positive result with no clinical basis.

Even without injection, the `maxScore: 999` sentinel in the JSON configs is fragile — if a question score weight exceeds expectation the real score could exceed 80 on PTSD legitimately due to a data error.

**Fix:**
- Clamp `totalScore` to `[0, config.maxScore]` before threshold matching
- Replace the `"CRITICAL"` fallback with an `IllegalStateException` — a score exceeding max is a data error, not a clinical finding
- Add a startup validation that every config's highest threshold covers `maxScore`

---

## P1 — High (Sprint 1)

---

### P1-1 · No CORS Configuration
**File:** `application.yaml` — not present

Any browser-based frontend (your own or a third party) making requests to this API will be blocked or, worse, allowed by default depending on Quarkus version. No `Access-Control-Allow-Origin` headers means either your own frontend can't call the API, or it's wide open.

**Fix:**
```yaml
quarkus:
  http:
    cors:
      ~: true
      origins: "https://your-frontend.com"
      methods: GET,POST,PUT,DELETE,OPTIONS
      headers: Content-Type,Authorization
      access-control-max-age: 24H
```
Never use `origins: "*"` once auth is in place — cookie/token leakage.

---

### P1-2 · Soft Delete Entirely Non-Functional
**File:** `BaseModel.java` — `boolean deleted`  
**Files:** All 5 service classes

The `deleted` field is declared on `BaseModel` and the column exists in the schema, but not a single Panache query filters on it. `DELETE /api/assessment/{id}` calls `deleteById()` which does a hard SQL delete anyway. The soft delete is dead infrastructure.

**Fix (pick one):**
- **Option A (Panache Filter):** Add a `@FilterDef` + `@Filter` on `BaseModel` and enable it globally in a CDI producer. All queries automatically exclude `deleted = true`.
- **Option B (Explicit):** Add `and deleted = false` to every `find()` call — brittle, error-prone.
- **Option C (Drop it):** Remove the `deleted` column, the field, and all constants referring to it. Use real deletes and rely on FK constraints.

Option A is the cleanest. Option C is honest if you have no audit requirement.

---

### P1-3 · No Input Validation on Any Request Body
**Files:** All 6 REST API classes, all record/request types

No `@Valid`, no `@NotNull`, no `@Size`, no `@Email`. Any field can be null, empty, 100,000 characters, or contain script tags.

**Concrete risks:**
- `participantName: "A".repeat(100000)` — Hibernate throws a constraint violation that leaks schema info in the 500 response
- `assessmentId: null` — NPE inside `AssessmentEngine.evaluate()`, caught by the broad try/catch, but still a 422 with internal message
- `participantEmail: "not-an-email"` — stored and indexed as-is

**Fix:**
- Add `quarkus-hibernate-validator` to `build.gradle`
- Annotate all record request types and models with Bean Validation constraints:
  ```java
  public record EvaluateRequest(
      @NotBlank String assessmentId,
      @NotBlank @Size(max=255) String participantName,
      @NotBlank @Email @Size(max=255) String participantEmail,
      @NotEmpty @Size(max=100) List<@Valid Response> responses
  ) {}
  ```
- Add `@Valid` on all REST method parameters
- Add a global `ExceptionMapper<ConstraintViolationException>` to return 400 with field-level errors

---

### P1-4 · No Rate Limiting
**File:** No rate limiting configuration exists anywhere

Every endpoint is unbounded. The evaluate endpoint writes to Postgres on every call.

**Attack surface:**
- Spam `POST /api/assessment-engine/evaluate` → fill Postgres disk, OOM, or exhaust connection pool
- Enumerate `GET /api/assessment-result/participant/{email}` at thousands of req/s

**Fix:**
- Add Quarkus `quarkus-cache` with `@CacheResult` for read-heavy endpoints (`/active`, `/with-questions`)
- Add rate limiting via a Quarkus `ContainerRequestFilter` using a sliding-window counter backed by an in-memory or Redis store
- For production: put a WAF or API gateway (Kong, AWS API Gateway) in front

---

### P1-5 · Partial Write Corruption on Multi-Response Save
**File:** `AssessmentEngine.java:123-131`

```java
private void saveResponses(String resultId, List<Response> responses) {
    for (Response response : responses) {
        response.setResultId(resultId);
        Response saved = responseService.create(response);  // @Transactional — nested tx
        if (saved == null) {
            throw new RuntimeException("...");
        }
    }
}
```

`ResponseService.create()` is annotated `@Transactional`. When called from within the outer `@Transactional` method on `AssessmentEngine`, the default JTA propagation is `REQUIRED` — which *joins* the outer transaction. So this is actually safe **as long as nothing changes propagation**. 

However: if response #8 throws a `RuntimeException`, the entire outer transaction rolls back — but `AssessmentResult` was already `persist()`ed in the same transaction and will also roll back. This is correct behavior. **The risk is documentation, not code** — the current structure is fragile and will break if someone adds `@Transactional(REQUIRES_NEW)` to `ResponseService` later.

**Fix:**
- Remove `@Transactional` from `ResponseService.create()` — writes should only be transactional at the service boundary that owns the unit of work (`AssessmentEngine`)
- Document the transaction boundary explicitly

---

### P1-6 · `OptimisticLockException` Surfaces as Unhandled 500
**Files:** `AssessmentService.java:19`, `AssessmentResultService.java`, all other service `update()` methods

```java
public Assessment update(String id, Assessment assessment) {
    assessment.setId(id);
    return getEntityManager().merge(assessment);  // throws OptimisticLockException on version conflict
}
```

Concurrent PUT requests on the same entity will throw `OptimisticLockException` from Hibernate. This is not caught anywhere. Quarkus will return a 500 with a stack trace that reveals your entity class names, field structure, and Hibernate version.

**Fix:**
- Add a global `ExceptionMapper<OptimisticLockException>` that returns HTTP 409 Conflict with a clean error body
- Optionally surface the current `version` value in GET responses so clients can implement optimistic-locking retry logic

---

### P1-7 · Stack Traces and Schema Info Leak in 500 Responses
**Files:** All REST endpoints — no global exception mapper exists

Any unhandled exception (NPE, constraint violation, `IllegalArgumentException`) produces a full Quarkus default error page with the exception class, message, and partial stack trace in the JSON response body.

**Fix:**
- Implement a global `@Provider ExceptionMapper<Throwable>` that:
  - Logs the full exception with a correlation ID
  - Returns only `{"errorId": "<uuid>", "message": "Internal error"}` to the client
- Add specific mappers for `ConstraintViolationException` (400), `NotFoundException` (404), `OptimisticLockException` (409)

---

### P1-8 · SmallRye Health Config in Wrong YAML Block
**File:** `application.yaml:16-20`

```yaml
micrometer:
    ...
    smallrye-health:          # ← nested under micrometer, not under quarkus
        root-path: /api/health
```

`smallrye-health` is a Quarkus extension config key — it must live under `quarkus:`, not `micrometer:`. As-is, health endpoints serve at the SmallRye default (`/q/health`), not `/api/health/live`. Your K8s liveness probe points to `/api/health/live` and will fail permanently.

**Fix:**
```yaml
quarkus:
    smallrye-health:
        root-path: /health    # combined with http.root-path=/api → /api/health
        liveness-path: live
        readiness-path: ready
```

---

### P1-9 · Scoring Config Loaded into Mutable Shared Singleton
**File:** `ConfigurableScoringEngine.java:22`

```java
private final Map<String, ScoringConfig> scoringConfigs = new HashMap<>();
```

`HashMap` is not thread-safe. `ConfigurableScoringEngine` is a `@Singleton` accessed concurrently by virtual threads. `loadConfigs()` runs once at construction (safe), but `registerConfig()` is a public write method that can be called at any time. Concurrent reads during a write produce undefined behavior.

**Fix:**
- Change to `ConcurrentHashMap`
- Make `ScoringConfig` and `ThresholdConfig` truly immutable (all fields `final`, no public setters)
- If `registerConfig()` is only needed for tests, scope it to `@IfBuildProfile("test")`

---

## P2 — Medium (Sprint 2)

---

### P2-1 · Score Injection via `Response.score` Field (Client Trust)
Covered in P0-3. This P2 tracks the secondary cleanup: the `score` column should be removed from the request deserialization path entirely. Mark it `@JsonIgnore` or remove it from the `Response` entity's JSON representation so it can never be submitted.

---

### P2-2 · `getScoringEngineType()` Default Falls Through to ADHD
**File:** `AssessmentEngine.java:151-156`

```java
default:
    return "ADHD_ASRS";  // silently mis-scores non-ADHD assessments
```

An assessment with type `"CUSTOM"` or a typo like `"DEPRESION"` gets scored using ADHD thresholds. The result is stored in the DB with no indication it was scored incorrectly.

**Fix:**
- Throw `IllegalArgumentException("Unsupported assessment type: " + type)` in the default case
- This surfaces at evaluation time, not silently in a stored result

---

### P2-3 · Scoring Config Load Failures Silent
**File:** `ConfigurableScoringEngine.java:47-49`

```java
} catch (Exception e) {
    System.err.println("Failed to load scoring config " + file + ": " + e.getMessage());
}
```

Uses `System.err`, not the JBoss logger. More importantly, the app starts successfully even if 6 of 7 scoring configs fail to load. The first evaluate request for that engine type throws `IllegalArgumentException`.

**Fix:**
- Replace `System.err.println` with `LOG.error(..., e)` for the full stack trace
- After `loadConfigs()`, assert `scoringConfigs.size() == configFiles.length` and throw a fatal exception if not — a startup failure is better than silent data corruption at runtime

---

### P2-4 · `timeLimitSeconds` Stored but Never Enforced
**File:** `Assessment.java` — `Integer timeLimitSeconds`  
**File:** `AssessmentEngine.java` — never reads this field

The assessment records a time limit. The engine ignores it. Participants can take unlimited time.

**Fix:**
- In `AssessmentEngine.evaluate()`, compare `request.getEndTime().minus(request.getStartTime())` against `assessment.getTimeLimitSeconds()`
- Return a failure result with `"Assessment time limit exceeded"` if over
- Note: `startTime` is currently set by the server in `evaluate()` to `Instant.now()` — for time enforcement to work, `startTime` must come from `startAssessment()`, stored in DB, and retrieved during evaluate

---

### P2-5 · `passingScore` Field Unused
**File:** `Assessment.java` — `Integer passingScore`  
**File:** `AssessmentEngine.java` — never read

The DB stores a `passing_score` per assessment. Nothing computes pass/fail against it. All 6 seeded assessments have it set to clinically meaningful values (e.g., PHQ-9: 10, AQ-50: 32).

**Fix:**
- Add `boolean passed` to `AssessmentEvaluationResult`
- Compute: `passed = totalScore >= assessment.getPassingScore()` (where applicable)

---

### P2-6 · N+1 Query Pattern in `with-questions`
**File:** `AssessmentRestAPI.java` — `GET /assessment/{id}/with-questions`

```java
Assessment assessment = assessmentService.findById(id);
List<Question> questions = questionService.findByAssessmentId(id);
// Each question's answer options require another query
```

There's no `with-answers` endpoint but if one were added, it would trigger N queries (one per question) for answer options. Even current usage is 2 queries where 1 JOIN would suffice.

**Fix:**
- Use JPQL JOIN FETCH or a native query to load assessment + questions in one query
- If answer options needed: `SELECT a FROM Assessment a JOIN FETCH a.questions q JOIN FETCH q.answerOptions WHERE a.id = ?1` (requires `@OneToMany` mappings on entities)

---

### P2-7 · `InactiveTransactionException` References Deleted Infrastructure
**File:** `InactiveTransactionException.java`

```java
import jakarta.persistence.EntityTransaction;
private final EntityTransaction transaction;
```

This class was part of the old manual transaction management layer (deleted). It still exists but is never thrown. It references `EntityTransaction` which is the JPA resource-local transaction API — not used in a JTA/CDI context like Quarkus.

**Fix:** Delete the file. It's dead code that will confuse future developers.

---

### P2-8 · `PsycheProperties` Loads from Relative Filesystem Path
**File:** `PsychePropertiesImpl.java`

```java
loadProperties(Path.of("./psyche.properties"));
```

Loads from the JVM's working directory. In Docker this is `/app`. If this file doesn't exist, the class silently returns empty properties for all keys. If it's mounted (e.g., a misconfigured volume), it silently overrides all configured values with no schema validation.

**Fix:**
- Delete `PsycheProperties` and `PsychePropertiesImpl` — Quarkus provides a proper config system (`@ConfigProperty`, `@ConfigMapping`) that handles environment variables, system properties, and `application.yaml` with type safety and startup validation
- Replace any callers with `@ConfigProperty(name = "psyche.assessment.timeout-seconds") int timeoutSeconds`

---

### P2-9 · FastJSON2 Mixed with Jackson
**File:** `JsonUtils.java` — uses `com.alibaba.fastjson2.*`  
**File:** `ConfigurableScoringEngine.java` — uses `com.fasterxml.jackson.databind.ObjectMapper`

Two JSON libraries in the same project. FastJSON2 (Alibaba) has a weaker security track record than Jackson and is less commonly audited. Quarkus's REST serialization uses Jackson (via `quarkus-resteasy-reactive-jackson`). FastJSON2's `JSONReader.Feature` options can enable unsafe deserialization features if misused.

**Fix:**
- Remove FastJSON2 from `build.gradle`
- Replace `JsonUtils` with Jackson or with Quarkus's built-in JSON-B/Jackson CDI bean (`@Inject ObjectMapper`)

---

### P2-10 · No Database Health Check Wired to Readiness Probe
**File:** `StartupHealthChecker.java` — only checks an `AtomicBoolean`

The readiness probe returns UP even if Postgres is down — as long as startup completed. Quarkus has a built-in datasource health check (`quarkus-smallrye-health` + `quarkus-agroal`) that pings the DB. It's not being used.

**Fix:**
- Ensure `quarkus-smallrye-health` is in `build.gradle`
- The built-in `DatabaseConnectionHealthCheck` auto-registers when both extensions are present — no code needed
- Remove `StartupHealthChecker` or keep it only for the liveness probe (app started), use the built-in for readiness (DB reachable)

---

## P3 — Low / Technical Debt

---

### P3-1 · `ResultStatus.TIMEOUT` and `ResultStatus.ABANDONED` Never Used
**File:** `AssessmentResult.java:37-42`

Four states declared; two never set. Dead enum values create confusion about system capability.

**Fix:** Either implement TIMEOUT (requires P2-4 time limit fix) and ABANDONED (client-driven abandonment endpoint), or remove the unused values.

---

### P3-2 · `Assessment.type` Unique Constraint Prevents Multi-Variant Assessments
**File:** `V1__create_schema.sql` — `UNIQUE (type)` on assessment table

Only one ADHD assessment can ever exist. If you want PHQ-2 alongside PHQ-9 (same `DEPRESSION` type), you can't. If you want to version assessments (v1 vs v2), you can't.

**Fix:** Remove the unique constraint on `type`. Add a separate `slug` or `code` column (e.g., `assess-adhd-v2`) as the unique identifier used in API paths.

---

### P3-3 · `log:` Config Block at Root Level (Not Under `quarkus:`)
**File:** `application.yaml:56-65`

```yaml
log:             # ← root level
    level: INFO
```

Quarkus logging config must be under `quarkus:`. This may be silently ignored depending on Quarkus version, with logging falling back to defaults.

**Fix:** Move the entire `log:` block under `quarkus:`.

---

### P3-4 · `hibernate-orm.packages` Redundant with Entity Scanning
**File:** `application.yaml:41`

Quarkus Hibernate ORM scans all `@Entity` classes automatically at build time. The `packages` config is unnecessary and can cause confusion if packages are renamed.

**Fix:** Remove the `packages` line.

---

### P3-5 · Question and AnswerOption Have No FK Integrity at DB Level
**File:** `V1__create_schema.sql`

`question.assessment_id`, `answer_option.question_id`, `response.result_id`, `response.question_id` are all `VARCHAR(255)` with indexes but no `FOREIGN KEY` constraints. Deleting an assessment doesn't cascade — orphaned questions remain. Deleting a question leaves orphaned answer options.

**Fix:** Add proper `FOREIGN KEY ... ON DELETE CASCADE` constraints in a new Flyway migration. This also removes the need for the manual cascade-delete endpoints (`DELETE /question/assessment/{id}`).

---

### P3-6 · `@Version` Field Named `v` — Misleading Column Name
**File:** `BaseModel.java` — `@Column(name = "v")`

The version column for optimistic locking is named `v` in the DB. Any DBA or analyst looking at the schema has no idea what it means.

**Fix:** Rename to `version` in a Flyway migration: `ALTER TABLE ... RENAME COLUMN v TO version`.

---

### P3-7 · HTTP Port Has a Space in YAML Expression
**File:** `application.yaml:25`

```yaml
port: ${ HTTP_PORT:22112 }   # ← space after ${ and before }
```

This is invalid YAML expression syntax in most Quarkus versions. The correct form is `${HTTP_PORT:22112}`. It may work due to lenient parsing but is not guaranteed.

**Fix:** `port: ${HTTP_PORT:22112}`

---

## Remediation Roadmap

### Phase 0 — Foundation (Now, before any feature work)
| # | Task | Issue |
|---|---|---|
| 1 | Add Quarkus OIDC + JWT auth, annotate all endpoints | P0-1 |
| 2 | Add ownership check on participant result endpoints | P0-2 |
| 3 | Move score computation server-side from `selectedOptionId` | P0-3 |
| 4 | Remove hardcoded credential defaults; use `.env` | P0-4 |
| 5 | Clamp scores, remove CRITICAL fallback | P0-5 |

### Phase 1 — Hardening (Sprint 1)
| # | Task | Issue |
|---|---|---|
| 6 | Add CORS config | P1-1 |
| 7 | Implement soft delete properly or drop it | P1-2 |
| 8 | Add Bean Validation + global exception mappers | P1-3, P1-7 |
| 9 | Add rate limiting | P1-4 |
| 10 | Fix transaction boundary on `saveResponses` | P1-5 |
| 11 | Add `ExceptionMapper<OptimisticLockException>` → 409 | P1-6 |
| 12 | Fix SmallRye Health YAML block placement | P1-8 |
| 13 | Replace `HashMap` with `ConcurrentHashMap` in scoring engine | P1-9 |

### Phase 2 — Correctness (Sprint 2)
| # | Task | Issue |
|---|---|---|
| 14 | `getScoringEngineType()` default throws instead of silently mis-scoring | P2-2 |
| 15 | Add startup assertion that all scoring configs loaded | P2-3 |
| 16 | Implement `timeLimitSeconds` enforcement | P2-4 |
| 17 | Implement `passingScore` pass/fail in result | P2-5 |
| 18 | Delete `InactiveTransactionException` | P2-7 |
| 19 | Replace `PsycheProperties` with `@ConfigProperty` | P2-8 |
| 20 | Remove FastJSON2, standardize on Jackson | P2-9 |
| 21 | Wire built-in DB health check to readiness probe | P2-10 |

### Phase 3 — Polish (Ongoing)
| # | Task | Issue |
|---|---|---|
| 22 | Implement TIMEOUT + ABANDONED states or remove them | P3-1 |
| 23 | Remove UNIQUE constraint on `assessment.type` | P3-2 |
| 24 | Move `log:` block under `quarkus:` | P3-3 |
| 25 | Add FK constraints with ON DELETE CASCADE to schema | P3-5 |
| 26 | Rename `v` column to `version` | P3-6 |
| 27 | Fix YAML port expression spacing | P3-7 |

---

## First Step: Authentication (P0-1)

The next implementation session starts here. Plan:

1. **Add dependencies** to `build.gradle`:
   ```groovy
   implementation 'io.quarkus:quarkus-oidc'
   implementation 'io.quarkus:quarkus-smallrye-jwt'
   implementation 'io.quarkus:quarkus-security'
   ```

2. **Configure OIDC** in `application.yaml` (provider TBD — Keycloak, Auth0, or Cognito):
   ```yaml
   quarkus:
     oidc:
       auth-server-url: ${OIDC_AUTH_SERVER_URL}
       client-id: ${OIDC_CLIENT_ID}
       credentials.secret: ${OIDC_CLIENT_SECRET}
       token.issuer: ${OIDC_ISSUER}
   ```

3. **Role taxonomy:**
   - `psyche-admin` — full CRUD on assessments, questions, answer options
   - `psyche-clinician` — read all results, no write
   - `psyche-participant` — submit and read own results only

4. **Annotate endpoints** with `@Authenticated` and `@RolesAllowed`

5. **Participant ownership filter** — inject `@Context SecurityContext` or `JsonWebToken`, compare `jwt.getSubject()` against `participantEmail`

6. **Decide on identity provider** before implementation — this doc is provider-agnostic but the config differs per provider