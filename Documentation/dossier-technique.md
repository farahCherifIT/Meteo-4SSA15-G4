# Dossier technique - Gestion Meteo (4SSA15-G4)

> Draft. To complete: team names, screenshots, final conclusions.

## 1. Presentation du projet

Gestion Meteo is a weather platform split into independent microservices: stations and sensors,
users and preferences, forecasts, measurements, air quality, risk detection and notifications.
A Vue 3 frontend consumes everything through a single entry point, the API Gateway.

Team: 5 members, one business service each, plus a shared Notification service and the frontend.

## 2. Architecture

Source diagrams: `Documentation/Diagrams/architecture-globale.png`, `class-global (3).png` and one class diagram per service.

- **Service discovery:** Eureka (8761, secured).
- **Gateway:** Spring Cloud Gateway (8085), routes `lb://<service>`, CORS for `http://localhost:5173`, one Swagger UI aggregating all services.
- **Database per service:** PostgreSQL (station, risque), MySQL (user, air-quality), MongoDB (measurement, notification), H2 (forecast).
- **Loose coupling:** services reference each other only by id; no shared database or entity.
- **Observability:** Spring Actuator (health, info, metrics), Eureka health check enabled.
- **Documentation API:** springdoc OpenAPI 3.1.1; the NestJS service exposes its own OpenAPI JSON.

## 3. Services

| Service | Port | DB | Main entities | Main endpoints |
|---|---|---|---|---|
| station-service | 8081 | PostgreSQL | City, Station, Sensor | `/stations`, `/stations/cities`, `/stations/sensors` |
| user-service | 8083 | MySQL | User, Preference, FavoriteLocation | `/users`, `/users/{id}/preference`, `/users/{id}/favorites`, `/users/subscribers/city/{cityId}` |
| forecast-service | 8084 | H2 | Forecast | `/forecasts` (filters `cityId`, `date`) |
| measurement-service | 8086 | MongoDB | Measurement | `/measurements`, `/measurements/latest?stationId=` |
| air-quality-service | 8087 | MySQL | AirQualityMeasurement, Pollutant | `/api/air-quality/measurements`, `/api/air-quality/pollutants` |
| risque-service | 8088 | PostgreSQL | RiskRule, Risk | `/risque/rules`, `/risque/risks`, `PATCH /risque/risks/{id}/resolve` |
| notification-service | 8089 | MongoDB | Notification | `/notifications`, `PATCH /notifications/{id}/read` |

Business rules worth mentioning:

- a city that still has stations cannot be deleted (409); deleting a station deletes its sensors;
- forecast: `minTemp <= maxTemp`, `source` defaults to MANUAL, the city is checked through Eureka;
- measurement: ids stay `Long` (counter collection `database_sequences`); timestamps in UTC;
- risque: one ACTIVE risk per rule and city, manual resolution;
- notification: channels (EMAIL, PUSH) are simulated by logging.

## 4. Communication

### 4.1 Synchronous (REST + OpenFeign + Eureka + LoadBalancer)

Validation of references before writing: 404 when the id does not exist, 503 when the target service is unavailable.

### 4.2 Asynchronous (RabbitMQ)

Durable queues on the default exchange, JSON messages (Spring AMQP `JacksonJsonMessageConverter`, `amqplib` on the NestJS side).

| Event | Queue | From | To |
|---|---|---|---|
| UserCreatedEvent | userCreatedQueue | user | notification |
| MeasurementCreatedEvent | measurementCreatedQueue | measurement | risque |
| RiskDetectedEvent | riskDetectedQueue | risque | notification |
| AirQualityDegradedEvent | airQualityDegradedQueue | air-quality | notification |

Publication is fire-and-forget and never breaks the CRUD (RabbitMQ failure is logged). The user event is sent after the transaction commits.
Consumers: Spring `@RabbitListener` with no endless requeue; notification-service acks, requeues once, then drops.

Chain example: measurement created -> one event per non-null value (TEMPERATURE, HUMIDITY, PRESSURE, WIND, RAINFALL) -> risque evaluates its rules -> RiskDetectedEvent -> notification-service asks user-service for the subscribers of the city -> one Notification per user.

## 5. Frontend

Vue 3 + Vite + vue-router. A generic config-driven page (table, filters, create/edit modal, actions) drives every resource;
the dashboard shows counts and active risks. All calls go to `VITE_API_URL` (the Gateway).

## 6. Technical choices and conventions

- Spring Boot 4.1.2, Spring Cloud 2025.1.3, Java 17 for all Spring modules; NestJS 12 (ESM) for notification.
- Layered code: entities, repositories, services, dto, controllers, exceptions; `ProblemDetail` error responses; jakarta validation on request DTOs.
- Eureka registration with `prefer-ip-address` and `ip-address=127.0.0.1`.
- Gateway Java-DSL routes use `preserveHostHeader()` so Swagger "Try it out" works through the Gateway.

## 7. Tests and demo

See the end-to-end scenario in `README.md`. Unit tests: `npm test` in notification-service; Spring modules: `./mvnw test`.

## 8. Limits and possible improvements

- notification channels are simulated; no real email/SMS/push provider;
- forecast uses local data (no external weather API);
- air-quality identifies the city by name; the cityId is resolved through station-service when publishing the event;
- no authentication yet (Gateway is open); Docker Compose not provided (services run locally).
