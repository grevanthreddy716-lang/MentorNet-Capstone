# Build the Spring Boot application with the project-pinned Java version.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

# Keep the deployed runtime small and run as an unprivileged user.
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 mentornet
COPY --from=build /workspace/target/mentornet-1.0.0.jar /app/mentornet.jar
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/mentornet.jar"]
