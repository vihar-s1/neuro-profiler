FROM eclipse-temurin:21-jre
WORKDIR /app
COPY neuro-profiler/build/quarkus-app /app
EXPOSE 22112
ENTRYPOINT ["java", "-jar", "/app/quarkus-run.jar"]
