package forecast_service.repositories;

import forecast_service.entities.Forecast;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ForecastRepository extends JpaRepository<Forecast, Long> {

    List<Forecast> findByCityId(Long cityId);

    List<Forecast> findByForecastDate(LocalDate forecastDate);

    List<Forecast> findByCityIdAndForecastDate(Long cityId, LocalDate forecastDate);

    /** Used when station-service announces that a city was deleted. */
    long deleteByCityId(Long cityId);
}
