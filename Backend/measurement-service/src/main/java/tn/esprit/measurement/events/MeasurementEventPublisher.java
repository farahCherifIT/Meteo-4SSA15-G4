package tn.esprit.measurement.events;

import tn.esprit.measurement.config.RabbitMQConfig;
import tn.esprit.measurement.entities.Measurement;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
@RequiredArgsConstructor
public class MeasurementEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /** Sends one MeasurementCreatedEvent for each value present in the measurement. */
    public void publishCreated(Measurement m) {
        LocalDateTime at = LocalDateTime.ofInstant(m.getTimestamp(), ZoneOffset.UTC);
        send(m, MeasureType.TEMPERATURE, m.getTemperature(), at);
        send(m, MeasureType.HUMIDITY, m.getHumidity(), at);
        send(m, MeasureType.PRESSURE, m.getPressure(), at);
        send(m, MeasureType.WIND, m.getWindSpeed(), at);
        send(m, MeasureType.RAINFALL, m.getRainfall(), at);
    }

    private void send(Measurement m, MeasureType type, Double value, LocalDateTime at) {
        if (value == null) {
            return;
        }
        MeasurementCreatedEvent event = new MeasurementCreatedEvent(
                m.getId(), m.getStationId(), m.getCityId(), type, value, at);
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.MEASUREMENT_CREATED_QUEUE, event);
            log.info("MeasurementCreatedEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("RabbitMQ unavailable, MeasurementCreatedEvent not sent: {}", e.getMessage());
        }
    }
}
