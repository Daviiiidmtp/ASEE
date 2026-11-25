FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
RUN mvn -q -B -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=compilacion /app/target/api-gateway.jar app.jar

ENV HOST=0.0.0.0 \
    PORT=8000

EXPOSE 8000
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
