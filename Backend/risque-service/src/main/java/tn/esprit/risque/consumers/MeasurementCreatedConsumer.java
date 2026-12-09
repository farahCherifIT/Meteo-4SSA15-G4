package tn.esprit.risque.consumers;

import tn.esprit.risque.config.RabbitMQConfig;
import tn.esprit.risque.events.MeasurementCreatedEvent;
import tn.esprit.risque.services.RiskEvaluationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class MeasurementCreatedConsumer {

    private final RiskEvaluationService evaluationService;

    @RabbitListener(queues = RabbitMQConfig.MEASUREMENT_CREATED_QUEUE)
    public void onMeasurementCreated(MeasurementCreatedEvent event) {
        log.info("MeasurementCreatedEvent received: {}", event);
        evaluationService.evaluate(event);
    }
}
