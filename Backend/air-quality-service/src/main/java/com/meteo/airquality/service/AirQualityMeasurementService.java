package com.meteo.airquality.service;

import com.meteo.airquality.entity.AirQualityMeasurement;
import com.meteo.airquality.producer.AirQualityProducer;
import com.meteo.airquality.repository.AirQualityMeasurementRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class AirQualityMeasurementService {

    private final AirQualityMeasurementRepository repository;
    private final AirQualityProducer airQualityProducer;

    public AirQualityMeasurementService(AirQualityMeasurementRepository repository,
                                        AirQualityProducer airQualityProducer) {
        this.repository = repository;
        this.airQualityProducer = airQualityProducer;
    }

    public List<AirQualityMeasurement> findAll() {
        return repository.findAll();
    }

    public AirQualityMeasurement findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Mesure " + id + " introuvable"));
    }

    public List<AirQualityMeasurement> findByCity(String city) {
        return repository.findByCityIgnoreCase(city);
    }

    public AirQualityMeasurement create(AirQualityMeasurement measurement) {
        // 1. Sauvegarde en MySQL (le niveau est calcule a partir de l'AQI)
        measurement.setId(null);
        AirQualityMeasurement saved = repository.save(measurement);

        // 2. Message simple
        String message = "Nouvelle mesure de qualite de l'air : " + saved.getCity()
                + " - AQI " + saved.getAqi() + " (" + saved.getLevel() + ")";

        // 3. Publication asynchrone dans RabbitMQ
        airQualityProducer.envoyerNotification(message);

        // 4. Reponse REST habituelle
        return saved;
    }

    public AirQualityMeasurement update(Long id, AirQualityMeasurement data) {
        AirQualityMeasurement existing = findById(id);
        existing.setCity(data.getCity());
        existing.setAqi(data.getAqi());
        existing.setPm25(data.getPm25());
        existing.setPm10(data.getPm10());
        existing.setNo2(data.getNo2());
        existing.setO3(data.getO3());
        if (data.getMeasuredAt() != null) {
            existing.setMeasuredAt(data.getMeasuredAt());
        }
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
