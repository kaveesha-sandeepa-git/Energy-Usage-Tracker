# Home Energy Tracker

Home Energy Tracker is a microservices-based application for recording household device energy usage, viewing consumption summaries, and generating AI-assisted energy insights. It also includes threshold-based email alerts, a React dashboard, and local monitoring tools.

## Features

- Store users and their devices in MySQL.
- Accept device energy readings over HTTP and publish them to Kafka.
- Store and aggregate energy readings in InfluxDB.
- Retrieve a user's device usage over a requested number of days.
- Generate overview and energy-saving tips with Ollama Cloud.
- Notify users by email when their configured energy threshold is exceeded.
- Route requests through an OAuth2/JWT-protected API gateway.
- View usage data in a React dashboard and inspect local metrics and Kafka messages.

## Architecture

```text
React + Vite dashboard
        |
        | /api/* (Vite development proxy)
        v
API Gateway :9000 <------ Keycloak :8091 (JWT issuer/JWK set)
        |
        +--> User Service     :8080 --> MySQL :3306
        +--> Device Service   :8081 --> MySQL :3306
        +--> Ingestion Service:8082 --> Kafka :9094
        +--> Usage Service    :8083 --> Kafka :9094
        |                         |--> InfluxDB :8072
        |                         |--> User/Device services
        |                         +--> Kafka energy-alert topic
        +--> Alert Service    :8084 --> Kafka :9094
        |                         |--> Mailpit SMTP :11025
        |                         +--> MySQL :3306
        +--> Insight Service  :8085 --> Usage Service
                                  +--> Ollama Cloud API

Prometheus :9090 scrapes the Spring services; Grafana is available at :3000.
Kafka UI is available at :8070, and the Mailpit UI is available at :18025.
```

The Compose file starts the supporting infrastructure (MySQL, Kafka, InfluxDB, Keycloak, Mailpit, Prometheus, and Grafana). The Spring Boot services are separate Maven applications and should be started from their module directories or from an IDE.

## Technology

- Java 21 project configuration, Spring Boot, Spring MVC, Spring Kafka, Spring Data JPA, and Spring Cloud Gateway MVC
- MySQL with Flyway migrations
- Apache Kafka
- InfluxDB 2.x and Flux
- Ollama Cloud through its OpenAI-compatible API and Spring AI
- Keycloak OAuth2/JWT
- React 19, TypeScript, Vite, and Lucide icons
- Prometheus, Grafana, and Mailpit
- Maven, JUnit 5, Spring MVC test support, Mockito, and Testcontainers (user-service integration tests)

## Prerequisites

- Docker Desktop with Docker Compose
- Java 21 or newer
- Maven
- Node.js and npm
- An Ollama Cloud API key for live insight generation
- A Keycloak realm configured as `het-security-realm` and a client/user capable of obtaining a bearer token

## Local setup

### 1. Configure secrets

Copy `.env.example` to `.env` at the repository root and set unique secret values:

```powershell
Copy-Item .env.example .env
```

The variables used by the Compose stack are:

| Variable | Used for |
|---|---|
| `MYSQL_ROOT_PASSWORD` | Application MySQL root account |
| `INFLUXDB_ADMIN_PASSWORD` | InfluxDB initial admin password |
| `INFLUXDB_TOKEN` | InfluxDB token used by usage-service |
| `KEYCLOAK_MYSQL_ROOT_PASSWORD` | Keycloak database root account |
| `KEYCLOAK_DB_PASSWORD` | Keycloak database user |
| `KEYCLOAK_ADMIN_PASSWORD` | Keycloak admin user |
| `GRAFANA_ADMIN_PASSWORD` | Grafana admin user |
| `OLLAMA_API_KEY` | Ollama Cloud API key used by insight-service |

Use the same `MYSQL_ROOT_PASSWORD` and `INFLUXDB_TOKEN` values when launching the Spring services directly. Docker Compose reads `.env` automatically; a shell/IDE launching a Maven service may need these variables exported in that process's environment.

### 2. Start the supporting infrastructure

From the repository root:

```powershell
docker compose up -d
docker compose ps
```

Kafka's host-published ports are bound to loopback. Services running in this repository on the host use the configured local endpoints, including Kafka at `localhost:9094`.

The Compose file imports Keycloak realms from `docker/keycloak/realms`. Ensure the expected realm export is present and includes `het-security-realm`; otherwise configure/import the realm before using protected endpoints.

### 3. Start the Spring services

Run each service in its own terminal or launch it from an IDE. For example:

```powershell
Set-Location user-service
mvn spring-boot:run
```

Repeat for `device-service`, `ingestion-service`, `usage-service`, `alert-service`, `insight-service`, and `api-gateway`.

Before starting `insight-service`, provide `OLLAMA_API_KEY`. Before starting `usage-service`, provide `INFLUXDB_TOKEN`. The user, device, and alert services need `MYSQL_ROOT_PASSWORD`.

### 4. Start the frontend

```powershell
Set-Location frontend
npm install
npm run dev
```

Open the Vite URL printed in the terminal (normally `http://localhost:5173`). In development, requests under `/api` are proxied to `http://localhost:9000`. If the gateway is hosted elsewhere, set `VITE_API_BASE_URL` to its origin before starting Vite.

The dashboard asks for a user ID and a valid gateway bearer token. It sends the token in the `Authorization: Bearer ...` header and keeps it only in the current page state; it does not persist it. The frontend does not currently implement a Keycloak sign-in flow.

## API endpoints

Protected service calls should normally be made through the API gateway at `http://localhost:9000` with a valid Keycloak bearer token. The gateway also exposes service OpenAPI routes where configured.

### User service

Base path: `/api/v1/user`

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/v1/user` | Create a user |
| `GET` | `/api/v1/user/{id}` | Retrieve a user |
| `PUT` | `/api/v1/user/{id}` | Update a user |
| `DELETE` | `/api/v1/user/{id}` | Delete a user |

### Device service

Base path: `/api/v1/device`

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/v1/device/create` | Create a device |
| `GET` | `/api/v1/device/{id}` | Retrieve a device |
| `PUT` | `/api/v1/device/{id}` | Update a device |
| `DELETE` | `/api/v1/device/{id}` | Delete a device |
| `GET` | `/api/v1/device/user/{userId}` | List a user's devices |

### Ingestion service

`POST /api/v1/ingestion` accepts a JSON reading with a positive `deviceId`, a non-negative `energyConsumed`, and an ISO-8601 `timestamp`. For example:

```json
{
  "deviceId": 3,
  "energyConsumed": 0.75,
  "timestamp": "2026-12-30T08:00:00Z"
}
```

The endpoint responds with `202 Accepted` after Kafka acknowledges publication.

### Usage service

`GET /api/v1/usage/{userId}?days=3` returns per-device energy consumption for the requested period. The `days` query parameter defaults to `3`.

### Insight service

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/api/v1/insight/overview/{userId}` | Generate an overview using recent usage |
| `GET` | `/api/v1/insight/saving-tips/{userId}` | Generate energy-saving suggestions |

The insight service fetches usage data for the previous three days and calls Ollama Cloud. Live responses require a valid `OLLAMA_API_KEY` and network access to Ollama.

## Event and alert flow

1. Ingestion accepts a validated reading and publishes it to Kafka topic `energy-usage`.
2. Usage-service consumes readings and writes them to the InfluxDB `usage-bucket`.
3. Usage-service aggregates recent consumption, looks up device owners and thresholds, and publishes threshold alerts to `energy-alert`.
4. Alert-service consumes `energy-alert`, sends mail through the configured SMTP server, and records the send result in MySQL.
5. In local development, Mailpit captures mail. Its web UI is at `http://localhost:18025`.

Ingestion-service's parallel simulator is enabled by default and posts mock readings to the ingestion endpoint. Its defaults are 1,000 requests per 5-second interval across 10 worker threads. Adjust the `simulation.*` settings in `ingestion-service/src/main/resources/application.properties` if this load is not wanted.

## Monitoring and local tools

| Tool | URL | Notes |
|---|---|---|
| API gateway | `http://localhost:9000` | Protected service routes |
| Keycloak | `http://localhost:8091` | Identity provider; configure the expected realm |
| Kafka UI | `http://localhost:8070` | Inspect Kafka topics and messages |
| InfluxDB | `http://localhost:8072` | InfluxDB UI/API |
| Mailpit | `http://localhost:18025` | Captured email UI |
| Prometheus | `http://localhost:9090` | Metrics and scrape status |
| Grafana | `http://localhost:3000` | Local dashboards |

Prometheus is configured to scrape the Spring apps on the host, including the API gateway on port `9000`. Grafana provisioning definitions and a dashboard JSON are under `docker/grafana/provisioning`; the current Compose service does not mount these provisioning files, so they may need to be provisioned/imported in Grafana separately.

## Tests and checks

Run a module's Maven tests from that module, for example:

```powershell
Set-Location device-service
mvn test
```

Repeat for each service module. The user-service integration test uses Testcontainers and is skipped when Docker is unavailable.

Focused tests added during project work include:

- Device controller create, get, update, user listing, and delete requests
- Usage controller requested and default day ranges
- Insight overview and saving-tips endpoints
- Ingestion validation, invalid requests, and asynchronous Kafka acknowledgement response
- Alert-to-email dispatch and email send failure handling
- API gateway usage-route registration

The frontend checks are:

```powershell
Set-Location frontend
npm run build
npm run lint
```

## Project layout

```text
api-gateway/       OAuth2 resource server and service routing
alert-service/     Kafka alert consumer, email sender, and alert persistence
device-service/    Device REST API and persistence
ingestion-service/ Energy reading REST API, validation, and simulator
insight-service/   Ollama Cloud-backed insight API
usage-service/     Kafka usage consumer, InfluxDB queries, and alert evaluation
user-service/      User REST API, persistence, and Flyway migrations
frontend/          React + TypeScript dashboard
docker/            MySQL initialization, Prometheus, and Grafana configuration
docker-compose.yaml Local infrastructure definitions
```

## Recent work added

The following changes were made during the project review and implementation work:

- Switched insight-service from a locally hosted Ollama model to Ollama Cloud via the OpenAI-compatible endpoint, with the API key read from `OLLAMA_API_KEY`.
- Injected Spring AI's `ChatClient` into the insight service and corrected its usage-service base URL property.
- Corrected doubled-slash API gateway route predicates and added the usage-service gateway route.
- Corrected the API gateway JWK property binding to match the configured Keycloak JWK URL.
- Moved Compose and Spring-service MySQL/Influx credentials to environment variables and added `.env.example`.
- Bound Kafka's host ports to loopback rather than exposing the plaintext listener on all host interfaces.
- Added energy-reading payload validation and made ingestion acknowledge the HTTP request only after Kafka publication completes.
- Fixed the Flux device-ID predicate join and handled empty device-ID sets in usage queries.
- Added in-memory suppression of repeat threshold alerts while a user remains above their limit, resetting when they fall below it, disable alerts, or have no current usage data.
- Made email delivery failures remain visible to the caller while still recording failed-send status.
- Corrected the Prometheus API gateway scrape target to port `9000` and removed unused imports in device-service.
- Replaced the default Vite starter page with the Wattwise energy dashboard, API loading/error states, usage cards, device breakdown, and AI insight sections.
- Added focused controller/service tests across device, usage, insight, ingestion, alert, and API gateway modules.

At the time of those changes, 13 focused backend tests passed, and the frontend build and lint checks passed. These checks cover mocked/unit and MVC-slice behavior; they do not represent a verified live, authenticated, end-to-end run across all services and Ollama Cloud.
