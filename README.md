# Neuro-Profiler

**Neurodivergence Assessment Platform**

A comprehensive REST API platform for managing and delivering neurodivergence assessments including ADHD, Autism, Anxiety, Bipolar Disorder, and more. Built with Quarkus, PostgreSQL, and designed for Kubernetes deployment.

---

## 📋 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Tech Stack](#-tech-stack)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Database Schema](#-database-schema)
- [Deployment](#-deployment)
- [Configuration](#-configuration)
- [Development](#-development)
- [Contributing](#-contributing)
- [License](#-license)

---

## ✨ Features

### Core Features
- **Assessment Management**: Create, update, and manage neurodivergence assessments
- **Question Banks**: Define questions with multiple types (Multiple Choice, Likert Scale, Yes/No, Text)
- **Answer Options**: Configurable answer options with scoring weights
- **Assessment Results**: Track completed assessments with scoring
- **Response Tracking**: Store individual question responses
- **Flexible Querying**: Advanced filtering, sorting, and pagination
- **Soft Deletes**: Data retention with soft delete capability
- **Optimistic Locking**: Version-based concurrency control

### Assessment Types Supported
- ADHD Assessment
- Autism Spectrum Assessment
- Anxiety Assessment
- Bipolar Disorder Assessment
- Depression Assessment
- (Extensible for more types)

### Technical Features
- RESTful API with JSON support
- PostgreSQL database with JPA/Hibernate
- Kubernetes-native with Helm charts
- Prometheus metrics integration
- Health checks (liveness, readiness, startup)
- Virtual threads for high concurrency
- Clean architecture with domain-driven design

---

## 🏗️ Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         Client Layer                             │
│                    (REST API Consumers)                          │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                          Web Layer                               │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌───────────┐ │
│  │ Assessment  │ │  Question   │ │   Result    │ │  Response │ │
│  │    REST     │ │    REST     │ │    REST     │ │   REST    │ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └───────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                        Service Layer                             │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌───────────┐ │
│  │AssessmentSvc│ │ QuestionSvc │ │ ResultSvc   │ │ResponseSvc│ │
│  └─────────────┘ └─────────────┘ └─────────────┘ └───────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                       Repository Layer                           │
│  ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌───────────┐ │
│  │AssessmentRepo││QuestionRepo │ │ ResultRepo  │ │ResponseRepo││
│  └─────────────┘ └─────────────┘ └─────────────┘ └───────────┘ │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                      Infrastructure Layer                        │
│                    (PgTable, QueryBuilder)                       │
└─────────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────────┐
│                         PostgreSQL                               │
│  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌────────┐│
│  │assessment│ │ question │ │answer_opt│ │  result  │ │response││
│  └──────────┘ └──────────┘ └──────────┘ └──────────┘ └────────┘│
└─────────────────────────────────────────────────────────────────┘
```

---

## 🛠️ Tech Stack

| Component | Technology | Version |
|-----------|-----------|---------|
| **Framework** | Quarkus | 3.24.3 |
| **Language** | Java | 17+ |
| **Database** | PostgreSQL | 16.10 |
| **ORM** | Hibernate ORM + Panache | 7.0.5 |
| **Build Tool** | Gradle | 8.5 |
| **Container** | Docker | Latest |
| **Orchestration** | Kubernetes | Any |
| **Package Manager** | Helm | v3 |
| **Metrics** | Micrometer + Prometheus | Built-in |
| **Health** | SmallRye Health | Built-in |

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Gradle 8.5 or higher
- PostgreSQL 16.x (or Docker)
- Kubernetes cluster (for deployment)
- Helm v3 (for Kubernetes deployment)

### Quick Start

#### 1. Clone the Repository

```bash
git clone https://github.com/neuro-profiler/neuro-profiler.git
cd neuro-profiler
```

#### 2. Start PostgreSQL (Docker)

```bash
docker run -d \
  --name neuro-profiler-db \
  -e POSTGRES_USER=admin \
  -e POSTGRES_PASSWORD=admin \
  -e POSTGRES_DB=neuro_profiler \
  -p 5432:5432 \
  postgres:16.10-alpine
```

#### 3. Run the Application

```bash
# Development mode with hot reload
./gradlew quarkusDev

# Or build and run
./gradlew build
java -jar neuro-profiler/build/quarkus-app/quarkus-run.jar
```

#### 4. Verify

```bash
# Health check
curl http://localhost:8080/api/health

# List assessments
curl http://localhost:8080/api/assessment/search -H "Content-Type: application/json" -d '{}'
```

---

## 📖 API Documentation

### Base URL
```
http://localhost:8080/api
```

### Assessment Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/assessment/` | Create new assessment |
| `GET` | `/assessment/{id}` | Get assessment by ID |
| `GET` | `/assessment/{id}/with-questions` | Get assessment with questions |
| `GET` | `/assessment/{id}/results` | Get assessment results |
| `POST` | `/assessment/list` | Get multiple assessments |
| `POST` | `/assessment/search` | Search assessments |
| `PUT` | `/assessment/{id}/update` | Update assessment |
| `DELETE` | `/assessment/{id}` | Delete assessment |

### Question Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/question/` | Create new question |
| `GET` | `/question/{id}` | Get question by ID |
| `GET` | `/question/assessment/{assessmentId}` | Get questions by assessment |
| `POST` | `/question/list` | Get multiple questions |
| `POST` | `/question/search` | Search questions |
| `PUT` | `/question/{id}/update` | Update question |
| `DELETE` | `/question/{id}` | Delete question |

### Answer Option Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/answer-option/` | Create answer option |
| `GET` | `/answer-option/{id}` | Get answer option by ID |
| `GET` | `/answer-option/question/{questionId}` | Get options by question |
| `PUT` | `/answer-option/{id}/update` | Update answer option |
| `DELETE` | `/answer-option/{id}` | Delete answer option |

### Assessment Result Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/assessment-result/` | Create result |
| `GET` | `/assessment-result/{id}` | Get result by ID |
| `GET` | `/assessment-result/assessment/{assessmentId}` | Get results by assessment |
| `GET` | `/assessment-result/participant/{email}` | Get results by participant |
| `GET` | `/assessment-result/in-progress` | Get in-progress assessments |
| `PUT` | `/assessment-result/{id}/update` | Update result |
| `DELETE` | `/assessment-result/{id}` | Delete result |

### Response Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/response/` | Create response |
| `GET` | `/response/{id}` | Get response by ID |
| `GET` | `/response/result/{resultId}` | Get responses by result |
| `GET` | `/response/result/{resultId}/question/{questionId}` | Get specific response |
| `PUT` | `/response/{id}/update` | Update response |
| `DELETE` | `/response/{id}` | Delete response |

### Example: Create an Assessment

```bash
curl -X POST http://localhost:8080/api/assessment/ \
  -H "Content-Type: application/json" \
  -d '{
    "name": "ADHD Assessment",
    "description": "Adult ADHD Self-Report Scale",
    "type": "ADHD",
    "timeLimitSeconds": 1800,
    "maxScore": 72,
    "passingScore": 36,
    "isActive": true
  }'
```

### Example: Create a Question

```bash
curl -X POST http://localhost:8080/api/question/ \
  -H "Content-Type: application/json" \
  -d '{
    "assessmentId": "<assessment-id>",
    "text": "How often do you have trouble wrapping up the final details of a project?",
    "order": 1,
    "type": "LIKERT_SCALE",
    "points": 1,
    "required": true
  }'
```

---

## 🗄️ Database Schema

### Entity Relationship Diagram

```
┌──────────────────┐       ┌──────────────────┐
│   Assessment     │       │    Participant   │
├──────────────────┤       ├──────────────────┤
│ id (PK)          │       │ (external)       │
│ name             │       │ - name           │
│ description      │       │ - email          │
│ type             │       └────────┬─────────┘
│ time_limit       │                │
│ passing_score    │                │
│ max_score        │                │
│ is_active        │                │
└────────┬─────────┘                │
         │                          │
         │ 1:N                      │ 1:N
         ▼                          ▼
┌──────────────────┐       ┌──────────────────┐
│    Question      │       │ AssessmentResult │
├──────────────────┤       ├──────────────────┤
│ id (PK)          │       │ id (PK)          │
│ assessment_id    │───────│ assessment_id    │
│ text             │       │ participant_name │
│ order            │       │ participant_email│
│ type             │       │ start_time       │
│ points           │       │ end_time         │
│ required         │       │ total_score      │
└────────┬─────────┘       │ interpretation   │
         │                 │ status           │
         │ 1:N             └────────┬─────────┘
         ▼                          │
┌──────────────────┐                │ 1:N
│  AnswerOption    │                ▼
├──────────────────┤       ┌──────────────────┐
│ id (PK)          │       │    Response      │
│ question_id      │       ├──────────────────┤
│ text             │       │ id (PK)          │
│ order            │       │ result_id        │
│ score_weight     │       │ question_id      │
│ is_correct       │       │ selected_option  │
└──────────────────┘       │ text_answer      │
                           │ score            │
                           └──────────────────┘
```

---

## 📦 Deployment

### Docker Deployment

#### Build Docker Image

```bash
# Build the application and Docker image
docker build -t neuro-profiler/neuro-profiler:latest .
```

#### Run with Docker Compose

Create `docker-compose.yml`:

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:16.10-alpine
    environment:
      POSTGRES_USER: admin
      POSTGRES_PASSWORD: admin
      POSTGRES_DB: neuro_profiler
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U admin"]
      interval: 10s
      timeout: 5s
      retries: 5

  neuro-profiler:
    image: neuro-profiler/neuro-profiler:latest
    ports:
      - "8080:8080"
    environment:
      POSTGRES_HOST: postgres
      POSTGRES_PORT: 5432
      POSTGRES_USERNAME: admin
      POSTGRES_PASSWORD: admin
      POSTGRES_DB: neuro_profiler
      APP_ENV: production
    depends_on:
      postgres:
        condition: service_healthy
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/api/health/live"]
      interval: 30s
      timeout: 3s
      retries: 3

volumes:
  postgres_data:
```

Run:
```bash
docker-compose up -d
```

### Kubernetes Deployment

#### Using Helm

```bash
# Install PostgreSQL
helm install postgres ./k8s/postgres \
  --namespace neuro-profiler \
  --create-namespace \
  --set auth.password=securepassword

# Install Neuro-Profiler
helm install neuro-profiler ./k8s/neuro-profiler \
  --namespace neuro-profiler \
  --set image.tag=latest \
  --set env.POSTGRES_HOST=postgres-svc \
  --set env.POSTGRES_PASSWORD=securepassword
```

#### Custom Values

Create `values-prod.yaml`:

```yaml
replicaCount: 3

image:
  repository: neuro-profiler/neuro-profiler
  tag: v1.0.0

resources:
  requests:
    memory: "1Gi"
    cpu: "500m"
  limits:
    memory: "2Gi"
    cpu: "1"

persistence:
  enabled: true
  size: 10Gi

ingress:
  enabled: true
  className: nginx
  hosts:
    - host: assessments.example.com
      paths:
        - path: /
          pathType: Prefix
```

Deploy:
```bash
helm install neuro-profiler ./k8s/neuro-profiler \
  --namespace neuro-profiler \
  -f values-prod.yaml
```

---

## ⚙️ Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `HTTP_PORT` | 8080 | Application HTTP port |
| `POSTGRES_HOST` | localhost | PostgreSQL host |
| `POSTGRES_PORT` | 5432 | PostgreSQL port |
| `POSTGRES_USERNAME` | admin | Database username |
| `POSTGRES_PASSWORD` | admin | Database password |
| `POSTGRES_DB` | neuro_profiler | Database name |
| `APP_ENV` | dev | Environment (dev/prod) |
| `QUARKUS_HIBERNATE_LOG_SQL` | false | Log SQL queries |
| `QUARKUS_LOG_CONSOLE_JSON_PRETTY` | false | Pretty print JSON logs |

### Application Configuration

Edit `neuro-profiler/src/main/resources/application.yaml`:

```yaml
quarkus:
  http:
    port: 8080
  datasource:
    db-kind: postgresql
    username: admin
    password: admin
    jdbc:
      url: jdbc:postgresql://localhost:5432/neuro_profiler
  hibernate-orm:
    database:
      generation: update  # use 'validate' for production
```

---

## 👨‍💻 Development

### Build Commands

```bash
# Clean build
./gradlew clean build

# Run tests
./gradlew test

# Development mode (hot reload)
./gradlew quarkusDev

# Build Docker image
docker build -t neuro-profiler:latest .

# Format code
./gradlew spotlessApply
```

### Project Structure

```
neuro-profiler/
├── neuro-profiler/
│   ├── src/main/
│   │   ├── java/io/foundry/neuro_profiler/
│   │   │   ├── core/           # Infrastructure layer
│   │   │   │   ├── db/         # Database abstraction
│   │   │   │   ├── infra/      # Core utilities
│   │   │   │   ├── filter/     # Query filtering
│   │   │   │   ├── query/      # Query building
│   │   │   │   ├── repository/ # Repository interfaces
│   │   │   │   └── update/     # Update operations
│   │   │   └── domain/         # Domain layer
│   │   │       ├── assessment/ # Assessment domain
│   │   │       ├── question/   # Question domain
│   │   │       ├── answer_option/ # Answer domain
│   │   │       ├── assessment_result/ # Result domain
│   │   │       └── response/   # Response domain
│   │   └── resources/
│   │       └── application.yaml
│   └── build.gradle
├── k8s/
│   ├── neuro-profiler/  # App Helm chart
│   └── postgres/        # DB Helm chart
├── Dockerfile
└── README.md
```

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

### Code Style

- Follow existing code conventions
- Use Spotless for formatting: `./gradlew spotlessApply`
- Write meaningful commit messages
- Add tests for new features

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 📞 Support

For issues and questions:
- Create an issue on GitHub
- Contact: team@neuro-profiler.io

---

*Built with ❤️ for the neurodivergent community*
