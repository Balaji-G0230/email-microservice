# ---------- Build stage ----------
FROM gradle:8.7-jdk17 AS build
WORKDIR /workspace

# Copy Gradle metadata first to leverage Docker layer cache for deps
COPY build.gradle settings.gradle gradle.properties* ./
COPY gradle ./gradle
# Warm up dependency cache (ignore non-zero if some tasks aren't present)
RUN gradle --no-daemon help || true

# Copy source and build the fat jar
COPY src ./src
RUN gradle --no-daemon clean bootJar -x test

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# Copy the freshly built jar (works for SNAPSHOT or release)
COPY --from=build /workspace/build/libs/*.jar /app/app.jar

# Optional JVM flags can be passed via JAVA_OPTS
ENV JAVA_OPTS=""

EXPOSE 8082

# Print the resolved topic at startup for sanity, then run the app
ENTRYPOINT ["sh","-c","echo \"APP_TOPIC=$APP_TOPIC\"; echo \"SPRING_APPLICATION_JSON=$SPRING_APPLICATION_JSON\"; java $JAVA_OPTS -jar /app/app.jar"]
