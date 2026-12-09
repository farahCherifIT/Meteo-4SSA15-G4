package com.meteo.airquality.events;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.meteo.airquality.config.RabbitMQConfig;
import com.meteo.airquality.entity.AirQualityMeasurement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Publishes an AirQualityDegradedEvent when a saved measurement is above the threshold.
 * The measurement only knows the city NAME, so the cityId is looked up in station-service (Eureka).
 * Never throws: a RabbitMQ or station-service problem must not break the CRUD.
 */
@Component
public class AirQualityEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AirQualityEventPublisher.class);

    @JsonIgnoreProperties(ignoreUnknown = true)
    record CityDto(Long id, String name) {
    }

    private final RabbitTemplate rabbitTemplate;
    private final DiscoveryClient discoveryClient;
    private final RestClient restClient = RestClient.create();
    private final int threshold;

    public AirQualityEventPublisher(RabbitTemplate rabbitTemplate,
                                    DiscoveryClient discoveryClient,
                                    @Value("${airquality.degraded-threshold:150}") int threshold) {
        this.rabbitTemplate = rabbitTemplate;
        this.discoveryClient = discoveryClient;
        this.threshold = threshold;
    }

    public void publishIfDegraded(AirQualityMeasurement m) {
        if (m.getAqi() <= threshold) {
            return;
        }
        try {
            Long cityId = findCityId(m.getCity());
            if (cityId == null) {
                log.warn("AirQualityDegradedEvent not sent: city '{}' not found in station-service", m.getCity());
                return;
            }
            AirQualityDegradedEvent event = new AirQualityDegradedEvent(
                    cityId, String.valueOf(m.getLevel()), m.getAqi(),
                    "Air quality " + m.getLevel() + " in " + m.getCity() + " (AQI " + m.getAqi() + ")",
                    m.getMeasuredAt());
            rabbitTemplate.convertAndSend(RabbitMQConfig.AIR_QUALITY_DEGRADED_QUEUE, event);
            log.info("AirQualityDegradedEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("AirQualityDegradedEvent not sent: {}", e.getMessage());
        }
    }

    private Long findCityId(String cityName) {
        List<ServiceInstance> instances = discoveryClient.getInstances("station-service");
        if (instances.isEmpty()) {
            throw new IllegalStateException("station-service not found in Eureka");
        }
        List<CityDto> cities = restClient.get()
                .uri(instances.get(0).getUri() + "/stations/cities")
                .retrieve().body(new ParameterizedTypeReference<List<CityDto>>() { });
        if (cities == null) {
            return null;
        }
        return cities.stream()
                .filter(c -> c.name() != null && c.name().equalsIgnoreCase(cityName))
                .map(CityDto::id).findFirst().orElse(null);
    }
}
