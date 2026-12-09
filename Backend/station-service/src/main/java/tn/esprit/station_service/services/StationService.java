package tn.esprit.station_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.station_service.dto.StationRequest;
import tn.esprit.station_service.entities.Station;
import tn.esprit.station_service.exceptions.ConflictException;
import tn.esprit.station_service.exceptions.ResourceNotFoundException;
import tn.esprit.station_service.repositories.CityRepository;
import tn.esprit.station_service.repositories.SensorRepository;
import tn.esprit.station_service.repositories.StationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StationService {

    private final StationRepository stationRepository;
    private final CityRepository cityRepository;
    private final SensorRepository sensorRepository;

    public List<Station> findAll(Long cityId) {
        return cityId == null ? stationRepository.findAll() : stationRepository.findByCityId(cityId);
    }

    public Station findById(Long id) {
        return stationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Station", id));
    }

    public Station create(StationRequest request) {
        checkCity(request.cityId());
        if (stationRepository.existsByCode(request.code())) {
            throw new ConflictException("Station code " + request.code() + " already exists");
        }
        return stationRepository.save(apply(new Station(), request));
    }

    public Station update(Long id, StationRequest request) {
        Station station = findById(id);
        checkCity(request.cityId());
        if (stationRepository.existsByCodeAndIdNot(request.code(), id)) {
            throw new ConflictException("Station code " + request.code() + " already exists");
        }
        return stationRepository.save(apply(station, request));
    }

    /** Deleting a station also deletes its sensors. */
    @Transactional
    public void delete(Long id) {
        Station station = findById(id);
        sensorRepository.deleteByStationId(id);
        stationRepository.delete(station);
    }

    private void checkCity(Long cityId) {
        if (!cityRepository.existsById(cityId)) {
            throw new ResourceNotFoundException("City", cityId);
        }
    }

    private Station apply(Station s, StationRequest r) {
        s.setCode(r.code());
        s.setName(r.name());
        s.setLatitude(r.latitude());
        s.setLongitude(r.longitude());
        s.setAltitude(r.altitude());
        s.setStatus(r.status());
        s.setInstalledAt(r.installedAt());
        s.setCityId(r.cityId());
        return s;
    }
}
