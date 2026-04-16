FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml ./pom.xml
COPY api-service/pom.xml ./api-service/pom.xml
COPY worker-service/pom.xml ./worker-service/pom.xml
COPY ai-service/pom.xml ./ai-service/pom.xml
COPY api-service/src ./api-service/src
COPY worker-service/src ./worker-service/src
COPY ai-service/src ./ai-service/src
RUN mvn -q -pl api-service -am -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/api-service/target/api-service-1.0.0-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
