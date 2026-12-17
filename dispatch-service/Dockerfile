FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/dispatch-service-1.0.0.jar app.jar
EXPOSE 9102
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "app.jar"]
