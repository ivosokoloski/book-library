FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml maven-settings.xml ./
RUN mvn -B -s maven-settings.xml dependency:go-offline
COPY src ./src
RUN mvn -B -s maven-settings.xml clean package -DskipTests

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
