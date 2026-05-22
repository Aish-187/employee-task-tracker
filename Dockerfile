# ============================================================
# Stage 1: Build
# ============================================================
FROM eclipse-temurin:17-jdk-alpine AS builder

WORKDIR /build

# Copy dependency manifest first – layer is cached until pom.xml changes
COPY pom.xml .
COPY checkstyle.xml .

# Download all dependencies offline (improves subsequent build speed)
RUN --mount=type=cache,target=/root/.m2 \
    apk add --no-cache maven && \
    mvn dependency:go-offline -q

# Copy source and build fat JAR (skip tests – tests run in CI before Docker build)
COPY src ./src
RUN --mount=type=cache,target=/root/.m2 \
    mvn package -DskipTests -q

# ============================================================
# Stage 2: Runtime – minimal JRE image
# ============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

# Security: run as non-root
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy only the fat JAR from builder
COPY --from=builder /build/target/employee-task-tracker-*.jar app.jar

RUN chown appuser:appgroup app.jar

USER appuser

# ── Environment Variables ──────────────────────────────────
# Override these at runtime: docker run -e APP_ENV=prod ...
ENV APP_ENV=production
ENV APP_VERSION=1.0.0

# Console app; no HTTP port. Expose 8080 for optional health endpoint.
EXPOSE 8080

# Health-check placeholder (adapt if REST endpoint added)
HEALTHCHECK --interval=30s --timeout=5s --retries=3 \
    CMD [ "sh", "-c", "exit 0" ]

ENTRYPOINT ["java", "-jar", "app.jar"]
