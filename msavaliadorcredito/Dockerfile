FROM maven:3.9.8-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

FROM openjdk:21
WORKDIR /app
COPY --from=build /app/target/*.jar ./app.jar
EXPOSE 8761
ARG RABBITMQ_SERVER=rabbitmq-host
ARG EUREKA_SERVER=localhost
ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.name=application-producer"]