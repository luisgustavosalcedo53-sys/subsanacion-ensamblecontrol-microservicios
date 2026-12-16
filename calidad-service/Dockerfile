FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml ./pom.xml
COPY calidad-service/pom.xml ./calidad-service/pom.xml
COPY calidad-service/src ./calidad-service/src
RUN mvn -q -f calidad-service/pom.xml package -DskipTests
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system --uid 10001 appuser && mkdir -p /app/data && chown -R appuser /app
COPY --from=build /workspace/calidad-service/target/calidad-service-1.0.0.jar /app/app.jar
USER appuser
EXPOSE 8084
ENTRYPOINT ["java","-XX:MaxRAMPercentage=65.0","-jar","/app/app.jar"]
