# Imagem do servidor (módulo :server). Compila dentro do Docker, então serve direto para o Render:
# não precisa gerar o JAR antes. Build local: docker build -t missao-marte-server .
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY gradlew settings.gradle build.gradle gradle.properties ./
COPY gradle ./gradle
COPY server ./server
RUN chmod +x gradlew && ./gradlew :server:bootJar --no-daemon -q

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/server/build/libs/server-1.0.0.jar app.jar
COPY server/entrypoint.sh /app/entrypoint.sh
RUN chmod +x /app/entrypoint.sh
# Sem banco configurado, usa H2 em /app/data (some a cada novo deploy no Render; ver docs/servidor.md).
ENV DB_URL=jdbc:h2:file:/app/data/missaomarte;DB_CLOSE_ON_EXIT=FALSE
EXPOSE 8080
ENTRYPOINT ["/app/entrypoint.sh"]
