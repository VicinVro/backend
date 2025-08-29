# ---- Build ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Use default Maven Central, no custom settings.xml
# Use BuildKit cache so deps persist between layers
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -U dependency:resolve-plugins dependency:resolve

COPY src ./src
RUN --mount=type=cache,target=/root/.m2 mvn -q -DskipTests -U package

# ---- Run ----
FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache curl && addgroup -S spring && adduser -S spring -G spring
USER spring:spring
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_OPTS=""
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s \
  CMD curl -fsS http://localhost:8080/actuator/health | grep -q '"status":"UP"' || exit 1
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
