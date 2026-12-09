package com.meteo.airquality.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AirQualityProducer {

    public static final String AIR_QUALITY_QUEUE = "airQualityQueue";

    private final RabbitTemplate rabbitTemplate;

    public AirQualityProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** Publie le message dans airQualityQueue (exchange par defaut). */
    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend(AIR_QUALITY_QUEUE, message);
        System.out.println("Notification envoyee a RabbitMQ : " + message);
    }
}
