# Gestion Meteo - microservices (4SSA15-G4)

Weather management platform built as a microservices architecture (ESPRIT, AWD course).
Spring Boot 4.1.2 / Spring Cloud 2025.1.3 / Java 17, one NestJS service, a Vue 3 frontend.

## Architecture

```
Vue 3 (5173) --> Gateway (8085) --> Eureka (8761) --> services
                                    RabbitMQ (5672) between services (events)
```

| Service | Port | Stack / database | Owner role |
|---|---|---|---|
| eureka | 8761 | Spring Cloud Eureka Server (basic auth admin/admin123) | infra |
| Gateway | 8085 | Spring Cloud Gateway (WebFlux), CORS for the frontend, aggregated Swagger | infra |
| station-service | 8081 | Spring Boot, PostgreSQL `station_db` | cities, stations, sensors |
| user-service | 8083 | Spring Boot, MySQL `userdb` | users, preferences, favorite cities |
| forecast-service (`Forcast/`) | 8084 | Spring Boot, H2 | forecasts |
| measurement-service | 8086 | Spring Boot, MongoDB `measurement_db` | measurements |
| air-quality-service | 8087 | Spring Boot, MySQL `airqualitydb` | air quality, pollutants |
| risque-service | 8088 | Spring Boot, PostgreSQL `risque_db` | risk rules and risks |
| notification-service | 8089 | NestJS 12 (ESM), MongoDB `notification_db` | notifications |
| Frontend | 5173 | Vue 3 + Vite, talks ONLY to the Gateway | UI |

Services reference each other only by id (`cityId`, `stationId`, `userId`, `riskId`).

### Gateway routes

`/stations/**`, `/api/air-quality/**`, `/users/**`, `/forecasts/**`, `/measurements/**`, `/risque/**`, `/notifications/**`
(all `lb://<service>` through Eureka). Swagger of every service is available from the Gateway Swagger UI.

### Synchronous calls (OpenFeign through Eureka)

- measurement, forecast, risque -> station-service (check that the city / station exists: 404 if unknown, 503 if the service is down)
- notification -> user-service `GET /users/subscribers/city/{cityId}` (users who favorited the city and enabled notifications)
- air-quality -> station-service `GET /stations/cities` (city name -> cityId)

### Asynchronous events (RabbitMQ, durable queues on the default exchange, JSON)

| Event | Queue | Publisher | Consumer |
|---|---|---|---|
| UserCreatedEvent | `userCreatedQueue` | user-service | notification-service |
| MeasurementCreatedEvent | `measurementCreatedQueue` | measurement-service | risque-service |
| RiskDetectedEvent | `riskDetectedQueue` | risque-service | notification-service |
| AirQualityDegradedEvent | `airQualityDegradedQueue` | air-quality-service (AQI above 150) | notification-service |
| CityDeletedEvent | `cityDeletedQueue` | station-service (city deleted) | forecast-service (deletes the forecasts of that city) |
| SevereForecastEvent | `severeForecastQueue` | forecast-service (STORMY / SNOWY, max >= 40 C, min <= 0 C, rain >= 80 %, wind >= 70) | notification-service |

risque-service evaluates each measurement against its active rules and keeps one ACTIVE risk per rule and city.
forecast-service is both a consumer (CityDeletedEvent) and a producer (SevereForecastEvent), like risque-service.

## Prerequisites

- JDK 17, Maven (or the `mvnw` of each module), Node 20+ (tested with 24)
- PostgreSQL (`postgres`/`root`; databases `station_db` and `risque_db` must exist)
- MySQL (XAMPP, user `root`, empty password; databases are created automatically)
- MongoDB on `localhost:27017` (for example `docker run -d --name mongo -p 27017:27017 mongo`)
- RabbitMQ on `localhost:5672` (guest/guest, management UI on 15672)

## Start order

1. Start PostgreSQL, MySQL, MongoDB, RabbitMQ (local installs), or run everything in Docker (see "Run everything with Docker" below).
2. `Backend/eureka` (8761), then `Backend/Gateway` (8085).
3. The business services, in any order: station, user, Forcast, measurement-service, air-quality-service, risque-service.
4. Notification service:
   ```
   cd Backend/notification-service
   npm install
   npm run start:dev      # or: npm run build && npm run start:prod
   ```
5. Frontend:
   ```
   cd Frontend
   npm install
   npm run dev            # http://localhost:5173
   ```
   The API URL is `VITE_API_URL` (default `http://localhost:8085`, see `Frontend/.env.example`).

Each Spring service: `cd Backend/<service>; ./mvnw spring-boot:run`.

## Run everything with Docker

`docker-compose.yml` starts the whole platform: the 4 databases / RabbitMQ, Eureka, the Gateway,
every service and the frontend (served by nginx on 5173). The Spring images copy the jar built on
the PC, so build the jars first:

```
cd Backend/<service>; ./mvnw -DskipTests clean package     # for each Spring service
docker compose up -d --build
```

Inside Docker the services reach each other by container name; `docker-compose.yml` overrides the
`localhost` settings with environment variables. The databases and RabbitMQ are published on other
PC ports (PostgreSQL 5433, MySQL 3307, MongoDB 27018, RabbitMQ 5673 / UI 15673) so they do not clash
with local installs. Stop the services started with mvnw / npm first (ports 8081-8089, 8761, 5173).

## Sample data

`node docker/remplir-donnees.mjs` adds 10 examples to every service through the Gateway (cities,
stations, sensors, users with preferences and favorites, forecasts, risk rules, measurements, air
quality, pollutants, risks). It can be run again: existing items are skipped. Notifications are
created by the RabbitMQ events.

## RabbitMQ end-to-end test

`node docker/tester-rabbitmq.mjs` checks every producer / consumer role: it creates a test city,
a subscribed user and a risk rule, triggers each of the 6 events, checks that the consumer reacted
(risk created, notification received, forecasts deleted) and prints how many messages went through
each queue. It cleans up after itself and exits with code 1 if a check fails.

## Quick checks

- Eureka dashboard: http://localhost:8761 (admin / admin123) - all services UP
- Gateway Swagger UI: http://localhost:8085/swagger-ui.html
- Health: `http://localhost:<port>/actuator/health` (notification-service: `/health`)
- RabbitMQ UI: http://localhost:15672 (Docker: http://localhost:15673)

## End-to-end scenario

1. Create a city and a station (Stations pages).
2. Create a user, add the city to its favorites (Users > detail page).
3. Create a risk rule for the city (Risk rules).
4. Create a measurement above the rule threshold (Measurements): a MeasurementCreatedEvent reaches risque-service, a risk is created, a RiskDetectedEvent reaches notification-service, which notifies the subscribers.
5. Create an air quality measurement for the same city name with an AQI above 150 to trigger an AirQualityDegradedEvent.
6. Check the Notifications page.

## Documentation

- UML diagrams: `Documentation/Diagrams/`
- Technical dossier (draft): `Documentation/dossier-technique.md`
- Demo script: `Documentation/demo-script.md`
