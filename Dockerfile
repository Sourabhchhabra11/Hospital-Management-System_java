
# Build stage
FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/hms-1.0.0.jar app.jar

ENV TZ=Asia/Kolkata

EXPOSE 10000

CMD ["sh", "-c", "java -Duser.timezone=Asia/Kolkata -Dserver.port=${PORT:-10000} -jar app.jar"]
