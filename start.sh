#!/bin/bash
# Запускает локальный PostgreSQL и приложение из каталога скрипта.
set -euo pipefail
APP_DIR="$(cd -- "$(dirname -- "$0")" && pwd)"
cd "$APP_DIR"
RUNTIME_DIR="${FARM_RUNTIME_DIR:-$HOME/Projects/farm-system}"
PG_BIN="${PG_BIN:-/opt/homebrew/bin}"
PG_DATA="${PG_DATA:-$RUNTIME_DIR/work/pgdata}"
PG_PORT="${PG_PORT:-55439}"
JAVA_HOME="${FARM_JAVA_HOME:-$RUNTIME_DIR/.tools/jdk-21.0.13.1+2/Contents/Home}"
MAVEN="${FARM_MAVEN:-$RUNTIME_DIR/.tools/apache-maven-3.9.11/bin/mvn}"
export JAVA_HOME
export PATH="$JAVA_HOME/bin:$PATH"
for tool in "$JAVA_HOME/bin/java" "$MAVEN" "$PG_BIN/pg_ctl" "$PG_BIN/pg_isready"; do
  if [[ ! -x "$tool" ]]; then
    printf 'Не найден инструмент: %s\n' "$tool" >&2
    exit 1
  fi
done
if [[ ! -f "$PG_DATA/PG_VERSION" ]]; then
  printf 'Не найден существующий кластер PostgreSQL: %s\n' "$PG_DATA" >&2
  exit 1
fi
export DB_URL="${DB_URL:-jdbc:postgresql://127.0.0.1:$PG_PORT/farm_system}"
export DB_USERNAME="${DB_USERNAME:-$(id -un)}"
export DB_PASSWORD="${DB_PASSWORD-}"
export ADMIN_EMAIL="${ADMIN_EMAIL:-admin@farm.local}"
export ADMIN_FULL_NAME="${ADMIN_FULL_NAME:-Администратор}"
if [[ -z "${ADMIN_PASSWORD:-}" ]]; then
  read -r -s -p 'Пароль администратора приложения: ' ADMIN_PASSWORD
  printf '\n'
fi
export ADMIN_PASSWORD
export SERVER_PORT="${SERVER_PORT:-8080}"
if command -v lsof >/dev/null && lsof -nP -iTCP:"$SERVER_PORT" -sTCP:LISTEN >/dev/null 2>&1; then
  printf 'Порт %s занят. Используйте другой, например: SERVER_PORT=8081 ./start.sh\n' "$SERVER_PORT" >&2
  exit 1
fi
if ! "$PG_BIN/pg_isready" -q -h 127.0.0.1 -p "$PG_PORT"; then
  "$PG_BIN/pg_ctl" -D "$PG_DATA" -l "$(dirname "$PG_DATA")/postgres.log" \
    -o "-p $PG_PORT -h 127.0.0.1 -k $(dirname "$PG_DATA")" -w start
fi
printf 'Запуск приложения: http://localhost:%s/login\nОстановка приложения: Ctrl+C. PostgreSQL останется запущенным.\n' "$SERVER_PORT"
exec "$MAVEN" "-Dmaven.repo.local=$RUNTIME_DIR/.tools/repository" spring-boot:run
