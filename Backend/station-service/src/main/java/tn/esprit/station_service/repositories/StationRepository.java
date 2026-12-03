package tn.esprit.station_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.station_service.entities.Station;

public interface StationRepository extends JpaRepository<Station, Long> {
}
