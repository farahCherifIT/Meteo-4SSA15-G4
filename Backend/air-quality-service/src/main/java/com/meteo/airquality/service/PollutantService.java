package com.meteo.airquality.service;

import com.meteo.airquality.entity.Pollutant;
import com.meteo.airquality.repository.PollutantRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PollutantService {

    private final PollutantRepository repository;

    public PollutantService(PollutantRepository repository) {
        this.repository = repository;
    }

    public List<Pollutant> findAll() {
        return repository.findAll();
    }

    public Pollutant findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Polluant " + id + " introuvable"));
    }

    public Pollutant create(Pollutant pollutant) {
        pollutant.setId(null);
        return repository.save(pollutant);
    }

    public Pollutant update(Long id, Pollutant data) {
        Pollutant existing = findById(id);
        existing.setCode(data.getCode());
        existing.setName(data.getName());
        existing.setUnit(data.getUnit());
        existing.setAlertThreshold(data.getAlertThreshold());
        existing.setDescription(data.getDescription());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
