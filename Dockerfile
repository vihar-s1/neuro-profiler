# ==================================================================================================
# Neuro-Profiler Dockerfile
# Multi-stage build for Quarkus application
# ==================================================================================================

# ----------------------------------------
# Stage 1: Build the application
# ----------------------------------------
FROM gradle:8.5-jdk17 AS builder

WORKDIR /build

# Copy gradle configuration files
COPY settings.gradle gradle.properties ./
COPY gradle ./gradle
COPY neuro-profiler/build.gradle ./neuro-profiler/

# Download dependencies (cached layer)
RUN gradle :neuro-profiler:dependencies --no-daemon || true

# Copy source code
COPY neuro-profiler/src ./neuro-profiler/src

# Build the application
RUN gradle :neuro-profiler:quarkusBuild --no-daemon -DskipTests

# ----------------------------------------
# Stage 2: Runtime image
# ----------------------------------------
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Install curl for health checks
RUN apk add --no-cache curl

# Create non-root user for security
RUN addgroup -g 1001 appgroup && \
    adduser -u 1001 -G appgroup -D appuser

# Copy the built application from builder stage
COPY --from=builder /build/neuro-profiler/build/quarkus-app/ /app/

# Change ownership to non-root user
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Expose application port (default: 8080 in containers, configurable via env)
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8080/api/health/live || exit 1

# Environment variables (defaults can be overridden)
ENV HTTP_PORT=8080 \
    POSTGRES_HOST=localhost \
    POSTGRES_PORT=5432 \
    POSTGRES_USERNAME=admin \
    POSTGRES_PASSWORD=admin \
    POSTGRES_DB=neuro_profiler \
    APP_ENV=production \
    QUARKUS_HIBERNATE_LOG_SQL=false \
    QUARKUS_LOG_CONSOLE_JSON_PRETTY=false

# Run the application
ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]
