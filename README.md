# Vendor Management System (Java JSP + MySQL)

This project is a Java-based Vendor Management System using **JSP/Servlets** and **MySQL**.

## Features

- Store vendor details (name, contact, email, phone, address)
- Update vendor records
- Track vendor supplies (item, quantity, unit price, date)
- Track vendor transactions (type, amount, date, notes)
- Display vendor summary and full history on a dashboard

## Tech Stack

- Java 17
- Jakarta Servlet + JSP
- Maven WAR project
- MySQL (Docker container)

## Run with one script (recommended)

Use `scripts/run-local.sh` to spin up the full app stack (MySQL + Tomcat) in one command.

### Prerequisites

- Docker daemon is running
- `scripts/run-local.sh` is executable

If needed:

```bash
chmod +x scripts/run-local.sh
```

### Start the app

```bash
./scripts/run-local.sh
```

After startup, open:

```text
http://localhost:8080/vendor-management-system/dashboard
```

### What the script does

1. Loads `.env` (if present)
2. Ensures WAR exists (`target/vendor-management-system.war`) and builds it if missing
3. Creates Docker network (`vms-network`)
4. Starts `vms-mysql` (MySQL 8.4)
5. Waits until DB is reachable
6. Starts `vms-app` (Tomcat 10.1) with WAR deployed
7. Waits until dashboard endpoint returns HTTP 200
8. Streams app logs in your terminal

### Stop the app

Press **Ctrl+C** in the same terminal.  
The script trap will stop and remove:

- `vms-app`
- `vms-mysql`
- `vms-network`

### Environment notes for script mode

- If `.env` has `DB_URL` with `localhost` or `127.0.0.1`, script rewrites it to `vms-mysql` for container networking.
- Optional runtime overrides:
  - `APP_PORT` (default `8080`)
  - `DB_PORT` (default `3306`)

Example custom ports:

```bash
APP_PORT=8081 DB_PORT=3307 ./scripts/run-local.sh
```

For deeper runtime details, see `dockerdoc.md`.

## Start MySQL container (Docker)

If Docker is already running, start MySQL with:

```bash
docker run -d \
  --name vms-mysql \
  -e MYSQL_ROOT_PASSWORD=rootpass \
  -e MYSQL_DATABASE=vendor_mgmt \
  -e MYSQL_USER=vms_user \
  -e MYSQL_PASSWORD=vms_password \
  -p 3306:3306 \
  mysql:8.4
```

If `vms-mysql` already exists, start it:

```bash
docker start vms-mysql
```

## Build

```bash
mvn clean package
```

The WAR file will be generated at:

```text
target/vendor-management-system.war
```

Deploy this WAR to a Servlet container like Tomcat 10.1+.

## Database configuration

The app reads DB settings from environment variables:

- `DB_URL` (default: `jdbc:mysql://localhost:3306/vendor_mgmt?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `DB_USER` (default: `vms_user`)
- `DB_PASSWORD` (default: `vms_password`)

### .env files

This repo now includes:

- `.env` (local values for this environment)
- `.env.example` (template you can copy for new setups)

Create your local env file:

```bash
cp .env.example .env
```

Load env variables in your shell before starting Tomcat/app:

```bash
set -a
source .env
set +a
```

On startup, the app auto-creates these tables if they do not exist:

- `vendors`
- `supplies`
- `vendor_transactions`
