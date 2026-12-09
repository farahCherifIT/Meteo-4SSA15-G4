package com.meteo.user_service.events;

import com.meteo.user_service.config.RabbitMQConfig;
import com.meteo.user_service.entities.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    /** Publishes UserCreatedEvent once the user is really committed in MySQL. */
    public void publishUserCreated(User user) {
        UserCreatedEvent event = new UserCreatedEvent(user.getId(), user.getEmail(), user.getCreatedAt());
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    send(event);
                }
            });
        } else {
            send(event);
        }
    }

    private void send(UserCreatedEvent event) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.USER_CREATED_QUEUE, event);
            log.info("UserCreatedEvent sent to RabbitMQ: {}", event);
        } catch (RuntimeException e) {
            log.warn("RabbitMQ unavailable, UserCreatedEvent not sent: {}", e.getMessage());
        }
    }
}
