package org.example.presentation.messaging;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.contracts.messaging.RabbitMqNames;
import org.example.domain.outbox.OutboxEventStatus;
import org.example.infrastructure.persistence.entity.OutboxEventEntity;
import org.example.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisher {

    private final JpaOutboxEventRepository outboxEventRepository;

    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelayString = "${outbox.publisher.fixed-delay-ms:5000}")
    @Transactional
    public void publishNewEvents() {
        List<OutboxEventEntity> events =
                outboxEventRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxEventStatus.NEW);

        for (OutboxEventEntity event : events) {
            try {
                String routingKey = resolveRoutingKey(event.getEventType());

                rabbitTemplate.convertAndSend(
                        RabbitMqNames.EXCHANGE,
                        routingKey,
                        event.getPayload(),
                        message -> {
                            message.getMessageProperties()
                                    .setContentType(MessageProperties.CONTENT_TYPE_JSON);
                            message.getMessageProperties()
                                    .setContentEncoding("UTF-8");
                            message.getMessageProperties()
                                    .setHeader("eventType", event.getEventType());
                            message.getMessageProperties()
                                    .setHeader("traceId", event.getTraceId());
                            return message;
                        }
                );

                event.setStatus(OutboxEventStatus.PUBLISHED);
                event.setPublishedAt(Instant.now());
                event.setErrorMessage(null);

                outboxEventRepository.save(event);

                log.info(
                        "Published storage outbox event: id={}, eventType={}, routingKey={}, traceId={}",
                        event.getId(),
                        event.getEventType(),
                        routingKey,
                        event.getTraceId()
                );
            } catch (Exception e) {
                event.setStatus(OutboxEventStatus.FAILED);
                event.setRetryCount(event.getRetryCount() + 1);
                event.setErrorMessage(e.getMessage());

                outboxEventRepository.save(event);

                log.error(
                        "Failed to publish storage outbox event: id={}, eventType={}",
                        event.getId(),
                        event.getEventType(),
                        e
                );
            }
        }
    }

    private String resolveRoutingKey(String eventType) {
        return switch (eventType) {
            case "OrderSentForApproval" -> RabbitMqNames.ORDER_SENT_FOR_APPROVAL_ROUTING_KEY;
            case "OrderApproved" -> RabbitMqNames.ORDER_APPROVED_ROUTING_KEY;
            case "OrderRejected" -> RabbitMqNames.ORDER_REJECTED_ROUTING_KEY;
            default -> throw new IllegalArgumentException("Unknown event type: " + eventType);
        };
    }
}
