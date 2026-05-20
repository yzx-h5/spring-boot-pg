ARG SERVICE_NAME=user-service

FROM gradle:9.2.0-jdk25 AS builder

ARG SERVICE_NAME

WORKDIR /app

COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY gradlew ./
COPY common-core ./common-core
COPY gateway-service ./gateway-service
COPY auth-service ./auth-service
COPY user-service ./user-service
COPY file-service ./file-service

RUN ./gradlew ":${SERVICE_NAME}:dependencies" --no-daemon || true

RUN ./gradlew ":${SERVICE_NAME}:clean" ":${SERVICE_NAME}:bootJar" -x test --no-daemon

FROM eclipse-temurin:25-jdk

ARG SERVICE_NAME

WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

RUN groupadd -r spring && useradd -r -g spring spring

COPY --from=builder /app/${SERVICE_NAME}/build/libs/*.jar /tmp/

RUN find /tmp -maxdepth 1 -type f -name '*-plain.jar' -delete \
    && mv /tmp/*.jar /app/app.jar

RUN chown spring:spring app.jar

USER spring:spring

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:${SERVER_PORT:-8080}/actuator/health/readiness || exit 1

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "--sun-misc-unsafe-memory-access=allow", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "app.jar"]
