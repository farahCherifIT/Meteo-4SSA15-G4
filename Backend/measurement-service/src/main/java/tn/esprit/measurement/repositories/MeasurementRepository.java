package tn.esprit.measurement.repositories;

import org.springframework.data.mongodb.repository.MongoRepository;
import tn.esprit.measurement.entities.Measurement;

import java.util.List;
import java.util.Optional;

public interface MeasurementRepository extends MongoRepository<Measurement, Long> {

    List<Measurement> findByStationId(Long stationId);

    List<Measurement> findByCityId(Long cityId);

    List<Measurement> findByStationIdAndCityId(Long stationId, Long cityId);

    Optional<Measurement> findFirstByStationIdOrderByTimestampDesc(Long stationId);
}
