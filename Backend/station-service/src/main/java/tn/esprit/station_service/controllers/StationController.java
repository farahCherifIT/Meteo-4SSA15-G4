package tn.esprit.station_service.controllers;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;   // (1) new import
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.station_service.entities.Station;
import tn.esprit.station_service.repositories.StationRepository;

import java.util.List;

@RestController
@RequestMapping("/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationRepository stationRepository;

    // (2) port of the instance that answers (8081 or 8091)
    @Value("${server.port}")
    private String port;

    // (3) hello now shows the port
    @GetMapping("/hello")
    public String hello() {
        return "Hello from station-service on port " + port;
    }

    @GetMapping
    public List<Station> getAll() {
        return stationRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Station> getById(@PathVariable Long id) {
        return stationRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Station add(@RequestBody Station station) {
        return stationRepository.save(station);
    }
}