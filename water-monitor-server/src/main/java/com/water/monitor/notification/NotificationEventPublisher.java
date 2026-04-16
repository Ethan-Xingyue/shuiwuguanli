package com.water.monitor.notification;

import com.water.monitor.notification.config.NotifyMqProperties;
import com.water.monitor.notification.dto.NotifyEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final NotifyMqProperties notifyMqProperties;

    public NotificationEventPublisher(RabbitTemplate rabbitTemplate, NotifyMqProperties notifyMqProperties) {
        this.rabbitTemplate = rabbitTemplate;
        this.notifyMqProperties = notifyMqProperties;
    }

    public void publish(NotifyEvent event) {
        rabbitTemplate.convertAndSend(
                notifyMqProperties.getExchange(),
                notifyMqProperties.getRoutingKey(),
                event
        );
    }
}
