package tn.esprit.station_service.events;

import java.time.LocalDateTime;

/** Published when a city is deleted, so the other services can clean their own data. */
public record CityDeletedEvent(Long cityId, String name, LocalDateTime deletedAt) {
}
