# Base image for the build stage
FROM eclipse-temurin:21-jdk-jammy AS builder

# Set the working directory
WORKDIR /build

# Copy only necessary files for the build process
COPY gradlew build.gradle settings.gradle ./
COPY gradle/ gradle/


# Pre-download dependencies to improve build performance
RUN ./gradlew dependencies --no-daemon

# Copy the source code into the build container
COPY src ./src

# Build the Spring Boot application JAR
RUN ./gradlew clean build -x test --no-daemon

# Base image for the runtime stage (JRE with Alpine)
FROM eclipse-temurin:21-jre-alpine

# Create a non-root user for better security
RUN addgroup dravoogroup && adduser --ingroup dravoogroup --disabled-password dravooapp
RUN apk update && apk add --no-cache curl
USER dravooapp

# Set the working directory for the runtime container
WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /build/build/libs/*.jar app.jar

# Expose the application port
EXPOSE 8080

# Set the entrypoint to run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]

# Specify health check (optional, but recommended for production)
#HEALTHCHECK --interval=30s --timeout=5s --start-period=30s CMD curl --fail http://localhost:8080/actuator/health || exit 1

