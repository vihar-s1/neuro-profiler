# Neuro-Profiler Development TODO

This file tracks ongoing and future development tasks for the Neuro-Profiler platform.

---

## ✅ Completed Tasks

### Phase 1: Core Domain Model (Completed)
- [x] Extended Assessment entity with scoring fields
- [x] Created Question, AnswerOption, AssessmentResult, Response entities
- [x] Implemented full CRUD: 5 Repositories, 5 Services, 5 REST APIs
- [x] Added 40+ REST endpoints

### Phase 2: Deployment (Completed)
- [x] Created minimal Dockerfile (2-stage build)
- [x] Fixed Helm charts with nil-safe templates
- [x] Configured NodePort service (port 30212 → 22112)
- [x] Kubernetes deployment successful
- [x] API endpoints responding

### Phase 3: Data Management (Completed)
- [x] Created config directory structure (`/config`)
- [x] JSON seed data for 6 assessments (ADHD, Autism, Anxiety, Bipolar, Depression, PTSD)
- [x] Implemented DataSyncService with internal APIs
- [x] Created Python sync script (`scripts/sync-data.py`)
- [x] Endpoints: `/internal/sync/all`, `/internal/sync/file`, `/internal/sync/files`
- [x] Support for syncing individual assessments by name

### Phase 4: Scoring System (Completed)
- [x] Created `core.scoring` package
- [x] Implemented single `ConfigurableScoringEngine` with JSON-driven thresholds
- [x] Created scoring config files for all 6 assessments in `/config/scoring/`
- [x] Implemented ScoringService with configurable engine
- [x] Added scoringEngineType field to Assessment model
- [x] Removed 6 individual engine classes in favor of single configurable engine

### Phase 5: Assessment Flow (Completed)
- [x] Created `core.assessment_engine` package
- [x] Implemented AssessmentEngine with evaluation logic
- [x] Created AssessmentEvaluationRequest/Result DTOs
- [x] Implemented REST API:
  - [x] `POST /internal/assessment-engine/start` - Start assessment session
  - [x] `POST /internal/assessment-engine/evaluate` - Submit and evaluate
  - [x] `POST /internal/assessment-engine/submit` - Submit responses

---

## 🔴 High Priority Tasks

### Integration Tests
- [ ] Create test infrastructure (Quarkus JUnit5, Testcontainers)
- [ ] Assessment CRUD tests
- [ ] Question CRUD tests
- [ ] Assessment taking flow tests
- [ ] Scoring engine tests
- [ ] Data sync tests
- [ ] API endpoint tests

### Seed Data Expansion
- [x] Complete ADHD assessment (18 questions) ✅
- [x] Complete Autism assessment (10 questions) ✅
- [x] Complete Anxiety assessment (7 questions) ✅
- [x] Complete Bipolar assessment (13 questions) ✅
- [x] Complete Depression assessment (9 questions - PHQ-9) ✅
- [x] Complete PTSD assessment (20 questions - PCL-5) ✅
- [x] Add standardized answer options per assessment type
- [x] Add scoring engines for all assessment types

### Assessment Flow Improvements
- [ ] Add timeout handling for assessments
- [ ] Implement partial save (auto-save responses)
- [ ] Add assessment resumption capability
- [ ] Track time spent per question
- [ ] Validate all questions answered before submission

---

## 🟡 Medium Priority Tasks

### API Documentation
- [ ] Add `quarkus-smallrye-openapi` dependency
- [ ] Add `@OpenAPIDefinition` annotation
- [ ] Document all REST endpoints with `@Operation`
- [ ] Add request/response schemas
- [ ] Enable Swagger UI at `/q/swagger-ui`

### Validation
- [ ] Add `quarkus-hibernate-validator` dependency
- [ ] Add `@NotNull`, `@Size` on entity fields
- [ ] Add custom validators for scoring ranges
- [ ] Add validation exception mapper
- [ ] Create validation error response DTO

### Error Handling
- [ ] Create standardized error response DTO
- [ ] Add global exception mapper
- [ ] Define error codes for common scenarios
- [ ] Add error logging with correlation IDs
- [ ] Create error documentation

### Performance
- [ ] Add database indexes on frequently queried fields
- [ ] Implement response caching for static data
- [ ] Add connection pool monitoring
- [ ] Profile slow endpoints
- [ ] Add request timeout configuration

---

## 🟢 Low Priority Tasks

### Health & Monitoring
- [ ] Fix health endpoint path configuration
- [ ] Add custom health indicators (database, disk space)
- [ ] Add business metrics (assessments completed, avg score)
- [ ] Configure Prometheus alerts
- [ ] Add distributed tracing (Jaeger/Zipkin)

### Logging
- [ ] Add structured logging for all requests
- [ ] Implement audit logging for assessments
- [ ] Add performance logging (slow queries)
- [ ] Configure log aggregation (ELK/Loki)
- [ ] Add log correlation IDs

### Security (Future - if needed)
- [ ] Add authentication (OIDC/JWT)
- [ ] Implement role-based access control
- [ ] Add API rate limiting
- [ ] Implement data encryption at rest
- [ ] Add HIPAA compliance features

### CI/CD
- [ ] Create GitHub Actions workflow
- [ ] Add automated testing on PR
- [ ] Build and push Docker image on merge
- [ ] Deploy to staging environment
- [ ] Add deployment approval gate

### Developer Experience
- [ ] Add pre-commit hooks (Spotless check)
- [ ] Create IDE setup guide
- [ ] Add Docker Compose for local development
- [ ] Create sample data loader
- [ ] Add development mode documentation

---

## 📝 Reference

### Useful Commands

```bash
# Build
./gradlew :neuro-profiler:build -x test

# Run locally
./gradlew quarkusDev

# Sync seed data
python scripts/sync-data.py sync

# Docker
docker build -t neuro-profiler:latest .
docker run -p 22112:22112 neuro-profiler:latest

# Kubernetes
helm upgrade neuro-profiler-dev ./k8s/neuro-profiler -n foundry-db

# Test API
curl http://localhost:22112/api/assessment/search -H "Content-Type: application/json" -d '{}'
curl http://localhost:30212/api/assessment/search  # Via NodePort
```

### Project Structure

```
neuro-profiler/
├── config/                      # Seed data JSON configs
│   ├── assessments/
│   │   ├── adhd-assessment.json
│   │   ├── autism-assessment.json
│   │   └── anxiety-assessment.json
│   ├── questions/
│   │   ├── adhd.json
│   │   ├── autism.json
│   │   └── anxiety.json
│   └── answer-options/
│       └── likert-scale.json
├── scripts/                     # Utility scripts
│   └── sync-data.py
├── neuro-profiler/
│   └── src/main/java/io/foundry/neuro_profiler/
│       ├── core/
│       │   ├── assessment_engine/  # Assessment evaluation
│       │   ├── data_sync/          # Data synchronization
│       │   └── scoring/            # Scoring engines
│       └── domain/                 # Domain models
└── k8s/                         # Kubernetes Helm charts
```

### API Endpoints

#### Public APIs
- `GET/POST /api/assessment/*` - Assessment management
- `GET/POST /api/question/*` - Question management
- `GET/POST /api/answer-option/*` - Answer option management
- `GET/POST /api/assessment-result/*` - Result management
- `GET/POST /api/response/*` - Response management

#### Internal APIs
- `POST /internal/sync/all` - Sync all seed data
- `POST /internal/sync/file` - Sync single file
- `GET /internal/sync/files` - List available files
- `POST /internal/assessment-engine/start` - Start assessment
- `POST /internal/assessment-engine/evaluate` - Evaluate assessment
- `POST /internal/assessment-engine/submit` - Submit responses

---

*Last updated: 2026-03-29*
