package tn.esprit.station_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.station_service.entities.City;

public interface CityRepository extends JpaRepository<City, Long> {
}
