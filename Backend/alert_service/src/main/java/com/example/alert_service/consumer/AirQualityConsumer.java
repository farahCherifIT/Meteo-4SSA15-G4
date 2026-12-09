package com.example.alert_service.consumer;

import com.example.alert_service.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class AirQualityConsumer {

    /** Recoit les messages publies par air-quality-service a chaque nouvelle mesure. */
    @RabbitListener(queues = RabbitMQConfig.AIR_QUALITY_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("   NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
