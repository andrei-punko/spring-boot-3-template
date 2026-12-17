FROM eclipse-temurin:21-jre-ubi10-minimal

RUN microdnf install -y curl-minimal \
    && microdnf clean all \
    && mkdir -p /app /var/log/spring-boot-3-template \
    && chown -R 1001:1001 /app /var/log/spring-boot-3-template

WORKDIR /app

COPY --chown=1001:1001 target/spring-boot-3-template-0.0.1-SNAPSHOT.jar /app/app.jar

USER 1001:1001

EXPOSE 9080

HEALTHCHECK --interval=1m --timeout=10s --start-period=30s --retries=3 \
    CMD curl -fsS http://127.0.0.1:9080/actuator/health || exit 1

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-Dspring.profiles.active=container", "-jar", "/app/app.jar"]
