#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
NETWORK_NAME="vms-network"
DB_CONTAINER="vms-mysql"
APP_CONTAINER="vms-app"
WAR_PATH="$ROOT_DIR/target/vendor-management-system.war"

if [ -f "$ROOT_DIR/.env" ]; then
  set -a
  # shellcheck disable=SC1091
  source "$ROOT_DIR/.env"
  set +a
fi

DB_PORT="${DB_PORT:-3306}"
APP_PORT="${APP_PORT:-8080}"
DB_USER="${DB_USER:-vms_user}"
DB_PASSWORD="${DB_PASSWORD:-vms_password}"
MYSQL_ROOT_PASSWORD="${MYSQL_ROOT_PASSWORD:-rootpass}"
MYSQL_DATABASE="${MYSQL_DATABASE:-vendor_mgmt}"
MYSQL_USER="${MYSQL_USER:-$DB_USER}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-$DB_PASSWORD}"
RAW_APP_DB_URL="${APP_DB_URL:-${DB_URL:-jdbc:mysql://vms-mysql:3306/vendor_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC}}"
APP_DB_URL="${RAW_APP_DB_URL/localhost/vms-mysql}"
APP_DB_URL="${APP_DB_URL/127.0.0.1/vms-mysql}"
CLEANED_UP=false

cleanup() {
  if [ "$CLEANED_UP" = true ]; then
    return
  fi
  CLEANED_UP=true
  echo
  echo "Stopping containers..."
  if [ -n "${LOG_PID:-}" ] && kill -0 "$LOG_PID" 2>/dev/null; then
    kill "$LOG_PID" 2>/dev/null || true
  fi
  docker rm -f "$APP_CONTAINER" "$DB_CONTAINER" >/dev/null 2>&1 || true
  docker network rm "$NETWORK_NAME" >/dev/null 2>&1 || true
  echo "Done."
}

trap cleanup EXIT INT TERM

echo "Preparing build artifact..."
if [ ! -f "$WAR_PATH" ]; then
  echo "WAR not found. Building with Maven container..."
  docker run --rm -v "$ROOT_DIR":/app -w /app maven:3.9-eclipse-temurin-17 mvn -q clean package
fi

echo "Creating Docker network if needed..."
docker network inspect "$NETWORK_NAME" >/dev/null 2>&1 || docker network create "$NETWORK_NAME" >/dev/null

echo "Removing existing containers if present..."
if docker ps -a --format '{{.Names}}' | grep -qx "$APP_CONTAINER"; then
  docker rm -f "$APP_CONTAINER" >/dev/null
fi
if docker ps -a --format '{{.Names}}' | grep -qx "$DB_CONTAINER"; then
  docker rm -f "$DB_CONTAINER" >/dev/null
fi

echo "Starting MySQL container..."
docker run -d \
  --name "$DB_CONTAINER" \
  --network "$NETWORK_NAME" \
  -e MYSQL_ROOT_PASSWORD="$MYSQL_ROOT_PASSWORD" \
  -e MYSQL_DATABASE="$MYSQL_DATABASE" \
  -e MYSQL_USER="$MYSQL_USER" \
  -e MYSQL_PASSWORD="$MYSQL_PASSWORD" \
  -p "${DB_PORT}:3306" \
  mysql:8.4 >/dev/null

echo "Waiting for MySQL to become healthy..."
until docker run --rm --network "$NETWORK_NAME" mysql:8.4 \
  mysql -h"$DB_CONTAINER" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" \
  -D"$MYSQL_DATABASE" -e "SELECT 1" >/dev/null 2>&1; do
  sleep 2
done

echo "Starting Tomcat app container..."
docker run -d \
  --name "$APP_CONTAINER" \
  --network "$NETWORK_NAME" \
  -p "${APP_PORT}:8080" \
  -e DB_URL="$APP_DB_URL" \
  -e DB_USER="$DB_USER" \
  -e DB_PASSWORD="$DB_PASSWORD" \
  -v "$WAR_PATH":/usr/local/tomcat/webapps/vendor-management-system.war \
  tomcat:10.1-jdk17-temurin >/dev/null

echo "Waiting for application endpoint..."
for _ in $(seq 1 30); do
  STATUS="$(curl -s -o /dev/null -w '%{http_code}' "http://localhost:${APP_PORT}/vendor-management-system/dashboard" || true)"
  if [ "$STATUS" = "200" ]; then
    break
  fi
  sleep 2
done

if [ "${STATUS:-}" != "200" ]; then
  echo "Application failed to become ready (last HTTP status: ${STATUS:-none})."
  docker logs "$APP_CONTAINER" | tail -n 100
  exit 1
fi

echo
echo "Application is running:"
echo "  http://localhost:${APP_PORT}/vendor-management-system/dashboard"
echo "Press Ctrl+C to stop both containers."
echo

docker logs -f "$APP_CONTAINER" &
LOG_PID=$!
wait "$LOG_PID"
