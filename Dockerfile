# 1. Construction : interface React + API (les tests tournent dans GitHub Actions)
FROM eclipse-temurin:17-jdk AS construction
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY frontend frontend
COPY src src
RUN sh mvnw -B -ntp -DskipTests package && cp target/stagetrack-api-*.jar app.jar

# 2. Image finale : seulement Java et l'application, sans droits administrateur
FROM eclipse-temurin:17-jre
WORKDIR /app
RUN useradd --system stagetrack
COPY --from=construction /app/app.jar app.jar
USER stagetrack
# réglages pour tenir dans 512 Mo de mémoire (offres gratuites)
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=45 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
