# Kör ./gradlew build först.
FROM eclipse-temurin:21-jre AS bas
WORKDIR /app
COPY app/build/libs/app.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]

# docker build --target test -t exempel-test .
FROM bas AS test
COPY testdata/build/libs/testdata.jar tillagg/
ENV LOADER_PATH=/app/tillagg

# Sist, så att "docker build ." utan --target alltid ger prod.
FROM bas AS prod
