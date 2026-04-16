package com.water.monitor.notification.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;

@Configuration
@EnableRabbit
public class NotifyMqConfig {

    @Bean
    public DirectExchange notifyExchange(NotifyMqProperties properties) {
        return new DirectExchange(properties.getExchange(), true, false);
    }

    @Bean
    public Queue notifyQueue(NotifyMqProperties properties) {
        return new Queue(properties.getQueue(), true);
    }

    @Bean
    public Binding notifyBinding(Queue notifyQueue,
                                 DirectExchange notifyExchange,
                                 NotifyMqProperties properties) {
        return BindingBuilder.bind(notifyQueue).to(notifyExchange).with(properties.getRoutingKey());
    }
}
