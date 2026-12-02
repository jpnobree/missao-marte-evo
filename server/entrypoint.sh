#!/bin/sh
# O Render entrega os dados do Postgres em partes (DB_HOST, DB_PORT, DB_NAME); aqui viram a URL JDBC.
if [ -n "$DB_HOST" ]; then
  export DB_URL="jdbc:postgresql://${DB_HOST}:${DB_PORT:-5432}/${DB_NAME}"
fi
# Limita a memória ao plano gratuito (512 MB).
exec java -XX:MaxRAMPercentage=75 -jar /app/app.jar
