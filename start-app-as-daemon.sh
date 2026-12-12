#!/usr/bin/env bash
set -euo pipefail

JAR=target/spring-boot-3-template-0.0.1-SNAPSHOT.jar

if [[ ! -f "$JAR" ]]; then
    echo "Build the jar first: mvn clean package" >&2
    exit 1
fi

# Precreate logs folder (logback writes logs/application.log into it).
mkdir -p logs

# Start app as a daemon. Console output is discarded; logback writes logs/application.log.
nohup java -jar "$JAR" --spring.profiles.active=dev >/dev/null 2>&1 &

echo "Started Spring Boot app (PID $!). Logs: logs/application.log"
