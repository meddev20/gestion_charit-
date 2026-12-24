# Build stage
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
# Download dependencies first to leverage the Docker cache
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Tests already run in the CI job that precedes this build
RUN mvn -B -q package -DskipTests && cp target/app-*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --destination layers

# Run stage: JRE only, no secret, non-root user
FROM eclipse-temurin:21-jre-alpine
RUN apk upgrade --no-cache \
    && addgroup -g 10001 app && adduser -D -H -u 10001 -G app app \
    && mkdir -p /app/uploads && chown app:app /app/uploads
WORKDIR /app
COPY --from=build /build/layers/dependencies/ ./
COPY --from=build /build/layers/spring-boot-loader/ ./
COPY --from=build /build/layers/snapshot-dependencies/ ./
COPY --from=build /build/layers/application/ ./
USER 10001:10001
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70" UPLOAD_DIR=/app/uploads
EXPOSE 8080 8081
HEALTHCHECK --interval=15s --timeout=3s --start-period=60s \
    CMD wget -qO- http://localhost:8081/actuator/health/readiness || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
