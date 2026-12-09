package tn.esprit.station_service.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.station_service.dto.SensorRequest;
import tn.esprit.station_service.entities.Sensor;
import tn.esprit.station_service.exceptions.ResourceNotFoundException;
import tn.esprit.station_service.repositories.SensorRepository;
import tn.esprit.station_service.repositories.StationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SensorService {

    private final SensorRepository sensorRepository;
    private final StationRepository stationRepository;

    public List<Sensor> findAll(Long stationId) {
        return stationId == null ? sensorRepository.findAll() : sensorRepository.findByStationId(stationId);
    }

    public Sensor findById(Long id) {
        return sensorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sensor", id));
    }

    public Sensor create(SensorRequest request) {
        checkStation(request.stationId());
        return sensorRepository.save(apply(new Sensor(), request));
    }

    public Sensor update(Long id, SensorRequest request) {
        Sensor sensor = findById(id);
        checkStation(request.stationId());
        return sensorRepository.save(apply(sensor, request));
    }

    public void delete(Long id) {
        sensorRepository.delete(findById(id));
    }

    private void checkStation(Long stationId) {
        if (!stationRepository.existsById(stationId)) {
            throw new ResourceNotFoundException("Station", stationId);
        }
    }

    private Sensor apply(Sensor s, SensorRequest r) {
        s.setType(r.type());
        s.setModel(r.model());
        s.setUnit(r.unit());
        s.setStatus(r.status());
        s.setInstalledAt(r.installedAt());
        s.setStationId(r.stationId());
        return s;
    }
}
