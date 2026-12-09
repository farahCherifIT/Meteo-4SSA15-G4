package tn.esprit.risque.events;

import tn.esprit.risque.config.RabbitMQConfig;
import tn.esprit.risque.entities.Risk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class RiskEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishRiskDetected(Risk risk) {
        RiskDetectedEvent event = new RiskDetectedEvent(
                risk.getId(), risk.getRuleId(), risk.getCityId(), risk.getRiskType(),
                risk.getLevel(), risk.getMessage(), risk.getDetectedAt());
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.RISK_DETECTED_QUEUE, event);
            log.info("RiskDetectedEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("RabbitMQ unavailable, RiskDetectedEvent not sent: {}", e.getMessage());
        }
    }
}
