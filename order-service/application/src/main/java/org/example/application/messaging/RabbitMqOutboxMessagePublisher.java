package org.example.application.messaging;

import lombok.RequiredArgsConstructor;
import org.example.contracts.messaging.RabbitMqNames;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        name = "app.outbox.publisher.transport",
        havingValue = "rabbit"
)
public class RabbitMqOutboxMessagePublisher implements OutboxMessagePublisher {

    private static final String ORDER_SENT_FOR_APPROVAL_EVENT_TYPE = "OrderSentForApproval";

    private final RabbitTemplate rabbitTemplate;

    @Override
    public void publish(String eventType, String payload, String traceId) {
        String routingKey = resolveRoutingKey(eventType);

        rabbitTemplate.convertAndSend(
                RabbitMqNames.EXCHANGE,
                routingKey,
                payload,
                message -> {
                    message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                    message.getMessageProperties().setHeader("eventType", eventType);
                    message.getMessageProperties().setHeader("traceId", traceId);
                    return message;
                }
        );
    }

    private String resolveRoutingKey(String eventType) {
        if (ORDER_SENT_FOR_APPROVAL_EVENT_TYPE.equals(eventType)) {
            return RabbitMqNames.ORDER_SENT_FOR_APPROVAL_ROUTING_KEY;
        }

        throw new IllegalArgumentException("Unsupported outbox event type: " + eventType);
    }
}
