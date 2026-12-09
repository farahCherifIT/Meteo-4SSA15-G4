package tn.esprit.station_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.station_service.entities.Sensor;

import java.util.List;

public interface SensorRepository extends JpaRepository<Sensor, Long> {

    List<Sensor> findByStationId(Long stationId);

    void deleteByStationId(Long stationId);
}
