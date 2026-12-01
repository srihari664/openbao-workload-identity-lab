# Java workload image; credentials are acquired in memory and never logged.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/openbao-java-workload-0.1.0-SNAPSHOT.jar /app/workload.jar
USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/workload.jar"]
