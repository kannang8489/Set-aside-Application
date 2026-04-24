# =============================================================================
# Stage 1 — Runtime: slim JRE 21
#
# The JAR is pre-built on the host (Windows) using Gradle and passed in via
# build context. This avoids CRLF/cross-platform issues when running Gradle
# inside a Linux container from a Windows host.
#
# Build the JAR first:
#   Windows:  gradlew.bat :web:bootJar -x test
#   Docker:   docker compose --env-file .env.docker up --build -d
# =============================================================================
FROM eclipse-temurin:21-jre-alpine AS runtime

# Non-root user for security (principle of least privilege)
RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

# Copy the pre-built Spring Boot fat JAR from the host build output.
# archiveFileName = 'set-aside-application.jar' (set in web/build.gradle)
COPY web/build/libs/set-aside-application.jar app.jar

# Ensure the non-root user owns the app files
RUN chown -R appuser:appgroup /app

USER appuser

# Expose the Spring Boot server port
EXPOSE 8080

# Health check — uses the Spring Boot Actuator liveness probe
HEALTHCHECK --interval=30s --timeout=10s --start-period=90s --retries=5 \
  CMD wget -qO- http://localhost:8080/actuator/health/liveness || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
