FROM gradle:8.5-jdk21 AS builder
WORKDIR /workspace
COPY --chown=gradle:gradle . .
RUN ./gradlew clean build -x test --no-daemon

FROM eclipse-temurin:21-jre-jammy
ARG JAR_FILE=build/libs/*.jar
WORKDIR /app
COPY --from=builder /workspace/${JAR_FILE} app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
