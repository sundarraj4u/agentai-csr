# syntax=docker/dockerfile:1.7

FROM gradle:8.14.3-jdk21 AS build

WORKDIR /workspace
COPY --chown=gradle:gradle . .
RUN --mount=type=secret,id=proxy_ca,required=false \
    if [ -f /run/secrets/proxy_ca ]; then \
        cp "$JAVA_HOME/lib/security/cacerts" /tmp/gradle-cacerts && \
        keytool -importcert -noprompt -alias build-proxy-ca \
            -file /run/secrets/proxy_ca \
            -keystore /tmp/gradle-cacerts \
            -storepass changeit >/dev/null && \
        JAVA_TOOL_OPTIONS="-Djavax.net.ssl.trustStore=/tmp/gradle-cacerts -Djavax.net.ssl.trustStorePassword=changeit" \
            gradle --no-daemon bootJar; \
    else \
        gradle --no-daemon bootJar; \
    fi

FROM eclipse-temurin:21-jre

WORKDIR /app
COPY --from=build /workspace/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
