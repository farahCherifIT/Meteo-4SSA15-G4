package com.meteo.airquality.repository;

import com.meteo.airquality.entity.Pollutant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PollutantRepository extends JpaRepository<Pollutant, Long> {
}
