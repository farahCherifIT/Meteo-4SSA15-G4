package forecast_service.events;

import java.time.LocalDateTime;

/** Received from station-service (same JSON fields as its CityDeletedEvent). */
public record CityDeletedEvent(Long cityId, String name, LocalDateTime deletedAt) {
}
