# --- Etapa 1: Frontend (React + Vite) ---
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend

# Instalar primero las dependencias para aprovechar la caché de Docker.
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

# --- Etapa 2: Backend (Spring Boot) con la SPA embebida ---
FROM maven:3.9-eclipse-temurin-21 AS backend-build
WORKDIR /app/backend

COPY backend/pom.xml ./
RUN mvn -B dependency:go-offline

COPY backend/src ./src
# Spring Boot sirve lo que esté en classpath:/static. Al copiar el build de
# Vite aquí, React y la API quedan en el mismo origen (no hay problemas de
# CORS, cookies ni CSRF).
COPY --from=frontend-build /app/frontend/dist ./src/main/resources/static/

RUN mvn -B clean package -DskipTests

# --- Etapa 3: Imagen de ejecución ---
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

COPY --from=backend-build /app/backend/target/*.jar app.jar

# Render inyecta PORT; el valor por defecto es para ejecutar la imagen en local.
ENV PORT=8090
EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
