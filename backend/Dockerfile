# Stage 1: Build Spring Boot executable JAR with Java 25
FROM maven:3.9.9-eclipse-temurin-25 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

# Stage 2: Lightweight JRE 25 runtime
FROM eclipse-temurin:25-jre
WORKDIR /app

RUN mkdir -p /app/private/license-documents
COPY --from=build /app/target/pharmaguard-backend-1.0.0.jar app.jar

EXPOSE 8082
ENV PORT=8082
ENV SPRING_PROFILES_ACTIVE=prod

ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT} -jar /app/app.jar"]
