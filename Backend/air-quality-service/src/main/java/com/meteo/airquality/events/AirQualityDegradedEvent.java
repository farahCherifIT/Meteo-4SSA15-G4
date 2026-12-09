package com.meteo.airquality.events;

import java.time.LocalDateTime;

/** Published event (consumed by notification-service). */
public record AirQualityDegradedEvent(
        Long cityId,
        String level,
        Integer aqi,
        String message,
        LocalDateTime measuredAt) {
}
