# Image of the service: Java 17 + the jar built on the PC.
# Build the jar first:   ./mvnw -DskipTests clean package   (or run construire-docker.ps1)
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
