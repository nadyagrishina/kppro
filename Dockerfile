FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B package

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /app/target/kppro-*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
