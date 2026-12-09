package tn.esprit.measurement.events;

import java.time.LocalDateTime;

/** One event per measured value (class-risque.png). */
public record MeasurementCreatedEvent(
        Long measurementId,
        Long stationId,
        Long cityId,
        MeasureType measureType,
        double value,
        LocalDateTime measuredAt) {
}
