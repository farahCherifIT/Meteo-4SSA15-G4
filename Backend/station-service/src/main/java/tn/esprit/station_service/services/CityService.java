package tn.esprit.station_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.station_service.dto.CityRequest;
import tn.esprit.station_service.entities.City;
import tn.esprit.station_service.events.CityEventPublisher;
import tn.esprit.station_service.exceptions.ConflictException;
import tn.esprit.station_service.exceptions.ResourceNotFoundException;
import tn.esprit.station_service.repositories.CityRepository;
import tn.esprit.station_service.repositories.StationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService {

    private final CityRepository cityRepository;
    private final StationRepository stationRepository;
    private final CityEventPublisher cityEventPublisher;

    public List<City> findAll() {
        return cityRepository.findAll();
    }

    public City findById(Long id) {
        return cityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("City", id));
    }

    public City create(CityRequest request) {
        return cityRepository.save(apply(new City(), request));
    }

    public City update(Long id, CityRequest request) {
        return cityRepository.save(apply(findById(id), request));
    }

    public void delete(Long id) {
        City city = findById(id);
        if (stationRepository.existsByCityId(id)) {
            throw new ConflictException("City " + id + " still has stations");
        }
        cityRepository.delete(city);
        // Asynchronous: forecast-service removes the forecasts of this city
        cityEventPublisher.publishCityDeleted(city);
    }

    private City apply(City city, CityRequest r) {
        city.setName(r.name());
        city.setCountry(r.country());
        city.setRegion(r.region());
        city.setLatitude(r.latitude());
        city.setLongitude(r.longitude());
        city.setTimezone(r.timezone());
        return city;
    }
}
