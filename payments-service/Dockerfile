# 1) Build stage: use Maven + JDK to build the jar
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy pom first to cache dependencies (faster rebuilds)
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline

# Now copy source and build
COPY src ./src
RUN mvn -q -DskipTests package

# 2) Run stage: small JRE image to run the built jar
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy the jar from build stage
COPY --from=build /app/target/*.jar app.jar

# App runs on 8081 (as per your application.yml)
EXPOSE 8081

# Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]
