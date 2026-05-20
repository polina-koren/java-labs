package org.example.presentation.config;

import org.example.contracts.messaging.RabbitMqNames;
import org.springframework.amqp.core.*;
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
        return QueueBuilder
                .durable(RabbitMqNames.STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE)
                .build();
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

    @Bean
    public Queue orderApprovedQueue() {
        return QueueBuilder
                .durable(RabbitMqNames.ORDER_ORDER_APPROVED_QUEUE)
                .build();
    }

    @Bean
    public Queue orderRejectedQueue() {
        return QueueBuilder
                .durable(RabbitMqNames.ORDER_ORDER_REJECTED_QUEUE)
                .build();
    }

    @Bean
    public Binding orderApprovedBinding(
            Queue orderApprovedQueue,
            DirectExchange carDealershipExchange
    ) {
        return BindingBuilder
                .bind(orderApprovedQueue)
                .to(carDealershipExchange)
                .with(RabbitMqNames.ORDER_APPROVED_ROUTING_KEY);
    }

    @Bean
    public Binding orderRejectedBinding(
            Queue orderRejectedQueue,
            DirectExchange carDealershipExchange
    ) {
        return BindingBuilder
                .bind(orderRejectedQueue)
                .to(carDealershipExchange)
                .with(RabbitMqNames.ORDER_REJECTED_ROUTING_KEY);
    }
}
