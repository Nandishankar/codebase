# Multi-stage build for CustodyMesh backend (Java 21 LTS)
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

COPY src src
RUN ./mvnw package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S custodymesh && adduser -S custodymesh -G custodymesh
RUN mkdir -p /app/storage/evidence && chown -R custodymesh:custodymesh /app

COPY --from=build --chown=custodymesh:custodymesh /app/target/custodymesh-backend-*.jar app.jar

USER custodymesh
EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=5s --retries=5 --start-period=20s \
  CMD wget -qO- http://localhost:8080/api/v1/health || exit 1

ENTRYPOINT ["java", "-jar", "/app/app.jar"]

