package forecast_service.services;

import forecast_service.dto.ForecastRequest;
import forecast_service.entities.Forecast;
import forecast_service.events.ForecastEventPublisher;
import forecast_service.exceptions.ResourceNotFoundException;
import forecast_service.repositories.ForecastRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ForecastService {

    private final ForecastRepository forecastRepository;
    private final ReferenceChecker references;
    private final ForecastEventPublisher eventPublisher;

    public List<Forecast> findAll(Long cityId, LocalDate date) {
        if (cityId != null && date != null) {
            return forecastRepository.findByCityIdAndForecastDate(cityId, date);
        }
        if (cityId != null) {
            return forecastRepository.findByCityId(cityId);
        }
        if (date != null) {
            return forecastRepository.findByForecastDate(date);
        }
        return forecastRepository.findAll();
    }

    public Forecast findById(Long id) {
        return forecastRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Forecast", id));
    }

    public Forecast create(ForecastRequest request) {
        references.requireCity(request.cityId());
        Forecast saved = forecastRepository.save(apply(new Forecast(), request));
        // Asynchronous: notification-service warns the subscribers if the weather is dangerous
        eventPublisher.publishIfSevere(saved);
        return saved;
    }

    public Forecast update(Long id, ForecastRequest request) {
        references.requireCity(request.cityId());
        return forecastRepository.save(apply(findById(id), request));
    }

    public void delete(Long id) {
        forecastRepository.delete(findById(id));
    }

    private Forecast apply(Forecast f, ForecastRequest r) {
        if (r.minTemp() > r.maxTemp()) {
            throw new IllegalArgumentException("minTemp must be less than or equal to maxTemp");
        }
        f.setCityId(r.cityId());
        f.setForecastDate(r.forecastDate());
        f.setMinTemp(r.minTemp());
        f.setMaxTemp(r.maxTemp());
        f.setHumidity(r.humidity());
        f.setWindSpeed(r.windSpeed());
        f.setPrecipitationProbability(r.precipitationProbability());
        f.setCondition(r.condition());
        f.setSource(r.source() == null || r.source().isBlank() ? "MANUAL" : r.source());
        f.setGeneratedAt(Instant.now());
        return f;
    }
}
