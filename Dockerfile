FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package*.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

FROM maven:3.9.9-eclipse-temurin-21 AS backend
WORKDIR /build
COPY backend/pom.xml ./pom.xml
RUN mvn dependency:go-offline -B
COPY backend/src ./src
COPY --from=frontend /frontend/dist ./src/main/resources/static
RUN mvn package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S careconnect && adduser -S careconnect -G careconnect
WORKDIR /app
COPY --from=backend /build/target/careconnect-1.0.0.jar ./app.jar
USER careconnect
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -Duser.timezone=Asia/Kolkata"
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]
