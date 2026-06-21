# Stage 1: build the executable jar with Maven
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy build config first so dependency resolution can be cached
COPY pom.xml .
RUN mvn -B dependency:go-offline

# Copy sources and build (runs tests as part of the lifecycle)
COPY src ./src
RUN mvn -B clean package

# Stage 2: minimal runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/uno-cli.jar ./uno-cli.jar

# Default run: a non-interactive quiet bot game. Override args at `docker run`.
ENTRYPOINT ["java", "-jar", "uno-cli.jar"]
CMD ["--bots", "3", "--games", "1", "--quiet"]
