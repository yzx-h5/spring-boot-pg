FROM gradle:9.2.0-jdk25 AS builder

WORKDIR /app

COPY build.gradle settings.gradle ./
COPY gradle ./gradle
COPY gradlew ./
COPY common-core/build.gradle common-core/build.gradle
COPY user-service/build.gradle user-service/build.gradle

RUN ./gradlew :user-service:dependencies --no-daemon || true

COPY common-core/src common-core/src
COPY user-service/src user-service/src

RUN ./gradlew :user-service:clean :user-service:bootJar -x test --no-daemon

FROM eclipse-temurin:25-jdk

WORKDIR /app

RUN groupadd -r spring && useradd -r -g spring spring

COPY --from=builder /app/user-service/build/libs/*.jar app.jar

RUN chown spring:spring app.jar

USER spring:spring

EXPOSE 8081

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD curl -f http://localhost:8081/api/health/alive || exit 1

ENTRYPOINT ["java", \
    "-XX:+UseContainerSupport", \
    "-XX:MaxRAMPercentage=75.0", \
    "--sun-misc-unsafe-memory-access=allow", \
    "-Djava.security.egd=file:/dev/./urandom", \
    "-jar", \
    "app.jar"]
