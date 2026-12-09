package com.meteo.user_service.services;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.meteo.user_service.clients.StationClient;
import com.meteo.user_service.exceptions.ResourceNotFoundException;
import com.meteo.user_service.exceptions.ServiceUnavailableException;

import java.util.function.Supplier;

/** Checks that an id held by this service really exists in the owning service. */
@Service
@RequiredArgsConstructor
public class ReferenceChecker {

    private final StationClient stationClient;

    public void requireCity(Long cityId) {
        check("City", cityId, "station-service", () -> stationClient.getCity(cityId));
    }

    public void requireStation(Long stationId) {
        check("Station", stationId, "station-service", () -> stationClient.getStation(stationId));
    }

    private void check(String resource, Long id, String service, Supplier<?> call) {
        try {
            call.get();
        } catch (FeignException.NotFound e) {
            throw new ResourceNotFoundException(resource, id);
        } catch (RuntimeException e) {
            throw new ServiceUnavailableException(service + " is unavailable, cannot validate "
                    + resource.toLowerCase() + "Id " + id);
        }
    }
}
