package com.meteo.airquality.repository;

import com.meteo.airquality.entity.AirQualityMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AirQualityMeasurementRepository extends JpaRepository<AirQualityMeasurement, Long> {

    List<AirQualityMeasurement> findByCityIgnoreCase(String city);
}
