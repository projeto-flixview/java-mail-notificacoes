FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/notification-service-1.0-SNAPSHOT.jar /app/notification-service.jar

ENTRYPOINT ["java", "-jar", "/app/notification-service.jar"]