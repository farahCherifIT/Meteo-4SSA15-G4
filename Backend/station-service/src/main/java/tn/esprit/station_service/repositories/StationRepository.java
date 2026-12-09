package tn.esprit.station_service.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.station_service.entities.Station;

import java.util.List;

public interface StationRepository extends JpaRepository<Station, Long> {

    List<Station> findByCityId(Long cityId);

    boolean existsByCityId(Long cityId);

    boolean existsByCode(String code);

    boolean existsByCodeAndIdNot(String code, Long id);
}
