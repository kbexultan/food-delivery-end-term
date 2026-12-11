#!/bin/sh
# Ответственный по плану: Zhiger. Написал: Bexultan.
# Выполняется ОДИН раз при первом старте пустого тома Postgres.
# Database per service: у каждого сервиса своя база и свой пользователь, сервисы не видят чужие таблицы.
# Логины и пароли приходят из переменных окружения (docker-compose.yml берёт их из .env).
set -e

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<-EOSQL
    CREATE USER $IDENTITY_DB_USERNAME WITH PASSWORD '$IDENTITY_DB_PASSWORD';
    CREATE DATABASE identity OWNER $IDENTITY_DB_USERNAME;

    CREATE USER $ORDER_DB_USERNAME WITH PASSWORD '$ORDER_DB_PASSWORD';
    CREATE DATABASE orders OWNER $ORDER_DB_USERNAME;

    CREATE USER $MENU_DB_USERNAME WITH PASSWORD '$MENU_DB_PASSWORD';
    CREATE DATABASE menu OWNER $MENU_DB_USERNAME;
EOSQL
