# Demo script (about 8 minutes)

Prerequisites: databases + RabbitMQ running (`docker compose up -d`, or your local installs),
Eureka, Gateway, the 7 services and the frontend started (see README.md).

## 0. Show the platform (1 min)
1. Eureka http://localhost:8761 (admin / admin123): the 8 services are UP.
2. Gateway Swagger http://localhost:8085/swagger-ui.html: one entry point, one definition per service.
3. RabbitMQ http://localhost:15672 (guest / guest), Queues tab: the 4 queues, each with 1 consumer.

## 1. Reference data (1 min) - frontend http://localhost:5173
1. **Cities** > New: `Tunis`, Tunisia (skip if it exists).
2. **Stations** > New: code `ST-001`, pick the city from the select, status ACTIVE.
3. **Sensors** > New: type TEMPERATURE, pick the station.
   Point out: services only store ids, the selects are filled from station-service through the Gateway.

## 2. User and welcome notification (1 min)
1. **Users** > New: any name and email.
   -> UserCreatedEvent: user-service -> `userCreatedQueue` -> notification-service.
2. **Notifications**: a USER_CREATED notification appears.
3. Open the user (detail page): add `Tunis` to the favorite cities, keep "Notifications enabled" checked.

## 3. Synchronous call with validation (1 min)
In Swagger, `POST /measurements` with `cityId: 0`: 404 "City 0 not found" (measurement-service asked station-service through Eureka).
Stop station-service and retry: 503. Start it again.

## 4. Measurement -> risk -> notification (2 min)
1. **Risk rules** > New: name `Heatwave`, type HEATWAVE, measure TEMPERATURE, operator GREATER_THAN, threshold 40, level HIGH, city Tunis, active.
2. **Measurements** > New: city Tunis, your station, temperature 45.
   -> MeasurementCreatedEvent (one per value) -> risque-service evaluates the rules -> ACTIVE risk
   -> RiskDetectedEvent -> notification-service asks user-service for the city subscribers.
3. **Risks**: the new ACTIVE risk. **Notifications**: a RISK_DETECTED notification for the user.
4. Create a second measurement at 46: no duplicate risk (one ACTIVE risk per rule and station).
5. Click **Resolve** on the risk.

## 5. Air quality event (1 min)
**Air quality** > New: city `Tunis` (same spelling), AQI 180.
-> AirQualityDegradedEvent -> an AIR_QUALITY_DEGRADED notification (AQI above 150 only).

## 6. Wrap up (30 s)
Dashboard: counts and active risks. Mention the limits from the technical dossier (simulated channels, no auth).

## If something goes wrong
- Swagger "Failed to load API definition": the service is not running or not yet registered in Eureka.
- No notification: check the notification-service terminal for `Event received on ...` and the queues in RabbitMQ.
- Frontend CORS errors: restart the Gateway.
