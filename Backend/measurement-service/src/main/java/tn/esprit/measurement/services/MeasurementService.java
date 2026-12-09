package tn.esprit.measurement.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.measurement.dto.MeasurementRequest;
import tn.esprit.measurement.entities.Measurement;
import tn.esprit.measurement.events.MeasurementEventPublisher;
import tn.esprit.measurement.exceptions.ResourceNotFoundException;
import tn.esprit.measurement.repositories.MeasurementRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MeasurementService {

    private static final String SEQUENCE = "measurement_sequence";

    private final MeasurementRepository measurementRepository;
    private final SequenceGeneratorService sequenceGenerator;
    private final ReferenceChecker references;
    private final MeasurementEventPublisher eventPublisher;

    public List<Measurement> findAll(Long stationId, Long cityId) {
        if (stationId != null && cityId != null) {
            return measurementRepository.findByStationIdAndCityId(stationId, cityId);
        }
        if (stationId != null) {
            return measurementRepository.findByStationId(stationId);
        }
        if (cityId != null) {
            return measurementRepository.findByCityId(cityId);
        }
        return measurementRepository.findAll();
    }

    public Measurement findById(Long id) {
        return measurementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Measurement", id));
    }

    public Measurement findLatest(Long stationId) {
        return measurementRepository.findFirstByStationIdOrderByTimestampDesc(stationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No measurement for station " + stationId));
    }

    public Measurement create(MeasurementRequest request) {
        checkReferences(request);
        Measurement measurement = new Measurement();
        measurement.setId(sequenceGenerator.next(SEQUENCE));
        measurement.setCreatedAt(Instant.now());
        Measurement saved = measurementRepository.save(apply(measurement, request));
        eventPublisher.publishCreated(saved);
        return saved;
    }

    public Measurement update(Long id, MeasurementRequest request) {
        checkReferences(request);
        return measurementRepository.save(apply(findById(id), request));
    }

    public void delete(Long id) {
        measurementRepository.delete(findById(id));
    }

    private void checkReferences(MeasurementRequest request) {
        references.requireStation(request.stationId());
        references.requireCity(request.cityId());
    }

    private Measurement apply(Measurement m, MeasurementRequest r) {
        m.setStationId(r.stationId());
        m.setCityId(r.cityId());
        m.setTimestamp(r.timestamp() != null ? r.timestamp()
                : m.getTimestamp() != null ? m.getTimestamp() : Instant.now());
        m.setTemperature(r.temperature());
        m.setHumidity(r.humidity());
        m.setPressure(r.pressure());
        m.setWindSpeed(r.windSpeed());
        m.setWindDirection(r.windDirection());
        m.setRainfall(r.rainfall());
        m.setSource(r.source());
        return m;
    }
}
