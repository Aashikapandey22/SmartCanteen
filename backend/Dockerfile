# ==========================================
# Stage 1: Build the Spring Boot application using Maven & Java 17
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /build

# Copy pom.xml first to take advantage of Docker layer caching for dependencies
COPY pom.xml .

# Download dependencies (offline cache)
RUN mvn dependency:go-offline -B || true

# Copy source code
COPY src ./src

# Build production JAR without running tests
RUN mvn clean package -DskipTests -B

# ==========================================
# Stage 2: Minimal Java 17 runtime container
# ==========================================
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Install curl for container health check probes if needed
RUN apk add --no-cache curl

# Copy compiled JAR from builder stage
COPY --from=builder /build/target/smart-canteen-backend-1.0.0.jar app.jar

# Render default port is 10000; default to 10000 if PORT environment variable is not passed
ENV PORT=10000
EXPOSE 10000

# Run Spring Boot application binding to 0.0.0.0 and listening on $PORT
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-10000} -Dserver.address=0.0.0.0 -jar app.jar"]
