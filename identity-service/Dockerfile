# Ответственный по плану: Bexultan. Написал: Bexultan.
# Сборка образа identity-service. Контекст сборки — КОРЕНЬ репозитория (см. docker-compose.yml),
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
# -pl identity-service -am: только этот модуль и то, от чего он зависит (common). Тесты уже прогнаны mvn verify.
# Кэш ~/.m2 между сборками, чтобы не скачивать зависимости каждый раз.
# sharing=locked: 4 образа собираются параллельно и не должны писать в кэш одновременно.
RUN --mount=type=cache,target=/root/.m2,sharing=locked chmod +x mvnw && ./mvnw -B -q -pl identity-service -am package -DskipTests

# --- Этап 2: в итоговом образе только JRE и jar (меньше размер, нет Maven и исходников) ---
FROM eclipse-temurin:21-jre
WORKDIR /app
# Не запускаем приложение от root
RUN groupadd --system app && useradd --system --gid app app
COPY --from=build /workspace/identity-service/target/identity-service-*.jar app.jar
USER app
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
