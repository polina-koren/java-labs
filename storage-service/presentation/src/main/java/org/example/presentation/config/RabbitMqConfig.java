package org.example.presentation.config;

import org.example.contracts.messaging.RabbitMqNames;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public DirectExchange carDealershipExchange() {
        return new DirectExchange(RabbitMqNames.EXCHANGE);
    }

    @Bean
    public Queue storageOrderSentForApprovalQueue() {
        return new Queue(RabbitMqNames.STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE, true);
    }

    @Bean
    public Binding orderSentForApprovalBinding(
            Queue storageOrderSentForApprovalQueue,
            DirectExchange carDealershipExchange
    ) {
        return BindingBuilder
                .bind(storageOrderSentForApprovalQueue)
                .to(carDealershipExchange)
                .with(RabbitMqNames.ORDER_SENT_FOR_APPROVAL_ROUTING_KEY);
    }
}
