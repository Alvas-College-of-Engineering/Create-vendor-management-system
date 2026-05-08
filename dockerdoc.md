# Docker Runtime Guide

This document explains how the server starts in Docker and how `scripts/run-local.sh` works.

## 1. What runs in Docker

The script starts two containers:

1. `vms-mysql` (MySQL 8.4)
2. `vms-app` (Tomcat 10.1 with deployed WAR)

It also creates a private Docker network:

- `vms-network`

Both containers are attached to this network so the app can reach MySQL via container hostname `vms-mysql`.

---

## 2. How to start

```bash
./scripts/run-local.sh
```

When startup succeeds, app URL:

```text
http://localhost:8080/vendor-management-system/dashboard
```

---

## 3. What the script does internally

## Step-by-step

1. Loads `.env` if present.
2. Resolves runtime variables (`DB_*`, `MYSQL_*`, ports, URLs).
3. Ensures WAR exists (`target/vendor-management-system.war`).
   - If missing, builds using Maven Docker image.
4. Creates `vms-network` (if missing).
5. Removes old `vms-app` / `vms-mysql` containers if they exist.
6. Starts MySQL container (`vms-mysql`).
7. Waits for MySQL readiness by running SQL query from another container on same network.
8. Starts Tomcat container (`vms-app`) and mounts WAR into webapps directory.
9. Waits until HTTP endpoint returns `200`.
10. Tails Tomcat logs in the terminal.

---

## 4. Ctrl+C behavior

When you press **Ctrl+C**:

- trap handler runs `cleanup()`
- stops/removes:
  - `vms-app`
  - `vms-mysql`
- removes network:
  - `vms-network`

So one command starts everything, and Ctrl+C tears it all down cleanly.

---

## 5. Important env behavior

- Script supports both `APP_DB_URL` and `DB_URL`.
- If URL contains `localhost` or `127.0.0.1`, script rewrites it to `vms-mysql` for container networking.
- Defaults:
  - MySQL port: `3306`
  - App port: `8080`
  - DB name: `vendor_mgmt`
  - DB user: `vms_user`

---

## 6. Manual checks

After startup:

```bash
docker ps
curl -I http://localhost:8080/vendor-management-system/dashboard
```

While running:

```bash
docker logs -f vms-app
docker logs -f vms-mysql
```

---

## 7. Troubleshooting

## Port already in use

- Change host ports with env values before running:
  - `APP_PORT`
  - `DB_PORT`

Example:

```bash
APP_PORT=8081 DB_PORT=3307 ./scripts/run-local.sh
```

## Build artifact missing

- Script auto-builds WAR if missing.
- If build fails, run manually:

```bash
docker run --rm -v "$PWD":/app -w /app maven:3.9-eclipse-temurin-17 mvn clean package
```
