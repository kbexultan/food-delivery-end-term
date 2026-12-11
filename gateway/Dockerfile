# Ответственный по плану: Zhiger. Написал: Bexultan.
# Сборка образа gateway. Контекст сборки — КОРЕНЬ репозитория (см. docker-compose.yml),
# потому что модулю нужен родительский pom.xml и модуль common.

# --- Этап 1: собираем jar внутри контейнера с JDK ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY common common
COPY gateway gateway
COPY identity-service identity-service
COPY order-service order-service
COPY menu-service menu-service
# -pl gateway -am: только этот модуль и то, от чего он зависит (common). Тесты уже прогнаны mvn verify.
RUN --mount=type=cache,target=/root/.m2,sharing=locked chmod +x mvnw && ./mvnw -B -q -pl gateway -am package -DskipTests

# --- Этап 2: только JRE и jar ---
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /workspace/gateway/target/gateway-*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
