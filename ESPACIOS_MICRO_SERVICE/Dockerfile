# Microservicio de Espacios (Spring Boot, Java 17).
# Se compila dentro de Docker: no hace falta tener Java ni Maven instalados.

# ---- 1) Compilación con Maven
FROM maven:3.9-eclipse-temurin-17 AS compilacion
WORKDIR /app
# Primero solo el pom.xml: así las dependencias se quedan en caché
# y no se vuelven a descargar si solo cambia el código.
COPY pom.xml .
RUN mvn -B -q dependency:go-offline
COPY src ./src
# Los tests se pasan aparte con "mvn test"; aquí solo se genera el .jar
RUN mvn -B -q package -DskipTests

# ---- 2) Imagen final: solo Java y el .jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=compilacion /app/target/espacios-1.0.0.jar app.jar

# Dentro del contenedor tiene que escuchar en todas las interfaces, no solo en 127.0.0.1
ENV HOST=0.0.0.0 \
    PORT=8082
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]
