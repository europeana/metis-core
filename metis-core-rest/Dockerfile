FROM eclipse-temurin:25-jre@sha256:daac5882d913911e9e6a8636545b89fa774963a97a2f18f57825d288246ff15a

ARG METIS_RUNTIME_ID=4004
RUN groupadd --gid "$METIS_RUNTIME_ID" metis \
    && useradd --uid "$METIS_RUNTIME_ID" --gid "$METIS_RUNTIME_ID" --create-home metis
COPY --chmod=0444 target/*.jar /app.jar

USER ${METIS_RUNTIME_ID}:${METIS_RUNTIME_ID}
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
