FROM eclipse-temurin:21-jre
WORKDIR /app
COPY psyche-app/build/quarkus-app /app
EXPOSE 22112
ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]
