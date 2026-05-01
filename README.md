# psyche

A self-hosted neurodivergence screening platform built on Quarkus. Supports seven validated clinical instruments — from a quick 18-item ADHD screen to the full 50-item Autism Spectrum Quotient. Results are scored and interpreted automatically; no external services required.

---

## Supported Assessments

| Assessment | Instrument | Items | Condition |
|---|---|---|---|
| ADHD | ASRS v1.1 (Adult ADHD Self-Report Scale) | 18 | ADHD |
| Anxiety | GAD-7 (Generalized Anxiety Disorder) | 7 | Generalised Anxiety |
| Autism — short | AQ-10 (Autism Spectrum Quotient) | 10 | Autism Spectrum |
| Autism — full | AQ-50 (Autism Spectrum Quotient) | 50 | Autism Spectrum |
| Bipolar | MDQ (Mood Disorder Questionnaire) | 13 | Bipolar Disorder |
| Depression | PHQ-9 (Patient Health Questionnaire) | 9 | Major Depression |
| PTSD | PCL-5 (PTSD Checklist for DSM-5) | 20 | PTSD |

### Clinical Background

**ASRS v1.1** — Kessler et al. (2005) for the WHO. Part A (items 1–6) is the validated screener; ≥4 positive responses is a positive screen for adult ADHD.

**GAD-7** — Spitzer et al. (2006). Seven items rated 0–3. Scores: 0–4 minimal, 5–9 mild, 10–14 moderate, 15–21 severe. Clinical cut-point: ≥10.

**AQ-10** — Allison et al. (2012). Rapid 10-item community screener derived from the AQ-50. Score ≥6 warrants referral for full diagnostic assessment.

**AQ-50** — Baron-Cohen et al. (2001), Cambridge Autism Research Centre. The original 50-item self-administered questionnaire measuring autistic traits across five domains: social skill, attention switching, attention to detail, communication, and imagination. Clinical threshold: ≥32. Mean score in autistic adults is ~35; neurotypical population mean is ~17. Questions have a scoring direction (A/D) — only agree or only disagree counts as a trait point, per item.

**MDQ** — Hirschfeld et al. (2000). 13-item lifetime screen for bipolar spectrum. Positive screen: ≥7 items endorsed, symptoms co-occurring, and moderate-to-serious functional impairment.

**PHQ-9** — Kroenke & Spitzer (2002). Nine items mapping directly to DSM-5 major depressive episode criteria. Scores: 0–4 minimal, 5–9 mild, 10–14 moderate, 15–19 moderately severe, 20–27 severe.

**PCL-5** — Weathers et al. (2013), National Center for PTSD. Twenty items aligned to DSM-5 PTSD criteria clusters (intrusion, avoidance, cognition/mood, arousal). Provisional PTSD threshold: ≥33.

> These are **screening tools only** — not diagnostic. A positive screen means a clinical evaluation by a qualified mental health professional is warranted.

---

## Tech Stack

- **Runtime**: Java 21, Quarkus 3.x
- **Database**: PostgreSQL 16 (Hibernate ORM 6, JPA 3.1)
- **Migrations**: Flyway — schema and seed data run automatically on startup (`migrate-at-start: true`)
- **Scoring**: Single configurable engine driven by JSON configs in `resources/scoring/`
- **Health / Metrics**: MicroProfile Health (liveness + readiness), Micrometer → Prometheus

---

## Running Locally

Requires Docker and Docker Compose.

```bash
docker compose up --build
```

The API starts on port `22112`. Flyway runs all migrations on first boot — no manual seed step needed.

Key environment variables (defaults shown):

```
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=psyche
POSTGRES_USERNAME=admin
POSTGRES_PASSWORD=admin
HTTP_PORT=22112
```

---

## API Overview

All routes are prefixed with `/api`.

### Assessments

| Method | Path | Description |
|---|---|---|
| `GET` | `/assessment/search` | List / search assessments |
| `GET` | `/assessment/{id}` | Get by ID |
| `GET` | `/assessment/{id}/with-questions` | Get with full question + option tree |
| `POST` | `/assessment/` | Create |
| `PUT` | `/assessment/{id}/update` | Update |
| `DELETE` | `/assessment/{id}` | Delete |

### Evaluation

| Method | Path | Description |
|---|---|---|
| `POST` | `/assessment-engine/evaluate` | Submit responses and receive scored result |
| `POST` | `/assessment-engine/start` | Open a session (returns result ID, `IN_PROGRESS`) |
| `POST` | `/assessment-engine/submit` | Submit responses to an existing session |

**Evaluate request:**
```json
{
  "assessmentId": "assess-aq50",
  "participantName": "Jane Doe",
  "participantEmail": "jane@example.com",
  "responses": [
    { "questionId": "q-aq50-01", "selectedOptionId": "ao-aq50-01-1", "score": 1 }
  ]
}
```

**Evaluate response:**
```json
{
  "completed": true,
  "result": {
    "id": "...",
    "totalScore": 38,
    "maxPossibleScore": 50,
    "interpretation": "Score at or above clinical threshold (32) — formal assessment strongly recommended",
    "status": "COMPLETED"
  }
}
```

### Health

| Path | Description |
|---|---|
| `GET /api/health/live` | Liveness probe |
| `GET /api/health/ready` | Readiness probe (includes DB check) |
| `GET /metrics` | Prometheus metrics |

---

## Project Structure

```
psyche/
├── src/main/java/io/foundry/psyche/
│   ├── core/
│   │   ├── assessment_engine/   # Orchestration — takes responses, returns scored result
│   │   ├── scoring/             # ConfigurableScoringEngine + JSON configs
│   │   ├── db/postgres/         # Generic PgTable / QueryBuilder abstraction
│   │   ├── health/              # MicroProfile Health checks
│   │   └── infra/               # Base model, config properties
│   └── domain/
│       ├── assessment/
│       ├── question/
│       ├── answer_option/
│       ├── assessment_result/
│       └── response/
├── src/main/resources/
│   ├── db/migration/            # V1 schema · V2 seed (6 assessments) · V3 AQ-50 seed
│   └── scoring/                 # JSON scoring configs per instrument
└── docker-compose.yml
```

---

## References

- Baron-Cohen S. et al. (2001). *The Autism-Spectrum Quotient (AQ).* J. Autism Dev. Disord.
- Allison C. et al. (2012). *Toward brief "Red Flags" for autism screening.* PLoS ONE.
- Kessler R.C. et al. (2005). *The WHO ADHD Self-Report Scale.* Arch. Gen. Psychiatry.
- Spitzer R.L. et al. (2006). *A Brief Measure for Assessing Generalized Anxiety Disorder.* Arch. Intern. Med.
- Kroenke K. & Spitzer R.L. (2002). *The PHQ-9: A New Depression Severity Measure.* Psychiatr. Annals.
- Hirschfeld R.M. et al. (2000). *Development and Validation of the Mood Disorder Questionnaire.* Am. J. Psychiatry.
- Weathers F.W. et al. (2013). *The PTSD Checklist for DSM-5 (PCL-5).* National Center for PTSD.
