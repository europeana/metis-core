FROM eclipse-temurin:25-jre@sha256:9d77fb5aea608a432ba5d27f56955e785b8f7f2f646672f702d1c662d4de556c

ARG METIS_RUNTIME_ID=4004
RUN groupadd --gid "$METIS_RUNTIME_ID" metis \
    && useradd --uid "$METIS_RUNTIME_ID" --gid "$METIS_RUNTIME_ID" --create-home metis
COPY --chmod=0444 target/*.jar /app.jar

USER ${METIS_RUNTIME_ID}:${METIS_RUNTIME_ID}
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
