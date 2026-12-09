package tn.esprit.risque.events;

import tn.esprit.risque.entities.MeasureType;

import java.time.LocalDateTime;

/** Consumed event (published by measurement-service), see class-risque.png. */
public record MeasurementCreatedEvent(
        Long measurementId,
        Long stationId,
        Long cityId,
        MeasureType measureType,
        double value,
        LocalDateTime measuredAt) {
}
