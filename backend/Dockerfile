# ==========================================
# Etapa 1: Construcción (Build)
# ==========================================
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copiar archivos de Maven (ahora estamos dentro de /backend)
COPY mvnw .
COPY .mvn ./.mvn
COPY pom.xml .
COPY src ./src

# Dar permisos, corregir finales de línea (CRLF a LF) y construir el JAR
RUN sed -i 's/\r$//' ./mvnw
RUN chmod +x ./mvnw
RUN ./mvnw clean package -DskipTests

# ==========================================
# Etapa 2: Imagen de Ejecución (Runtime)
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
# El JAR se genera en target/ relativo a la raíz del build (/app)
COPY --from=builder /app/target/spring-cafeteria-1.0.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
