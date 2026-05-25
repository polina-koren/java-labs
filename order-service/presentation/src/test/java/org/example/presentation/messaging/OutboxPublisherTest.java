package org.example.presentation.messaging;

import org.example.contracts.messaging.RabbitMqNames;
import org.example.domain.outbox.OutboxEventStatus;
import org.example.infrastructure.persistence.entity.OutboxEventEntity;
import org.example.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxPublisherTest {

    private final JpaOutboxEventRepository outboxEventRepository =
            mock(JpaOutboxEventRepository.class);

    private final RabbitTemplate rabbitTemplate =
            mock(RabbitTemplate.class);

    private final OutboxPublisher publisher =
            new OutboxPublisher(outboxEventRepository, rabbitTemplate);

    @Test
    void shouldPublishOrderSentForApprovalAndMarkEventPublished() {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ORDER");
        event.setEventType("OrderSentForApproval");
        event.setPayload("{\"orderId\":\"test\"}");
        event.setTraceId("trace-1");
        event.setStatus(OutboxEventStatus.NEW);
        event.setCreatedAt(Instant.now());
        event.setRetryCount(0);

        when(outboxEventRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxEventStatus.NEW))
                .thenReturn(List.of(event));

        publisher.publishNewEvents();

        verify(rabbitTemplate).convertAndSend(
                eq(RabbitMqNames.EXCHANGE),
                eq(RabbitMqNames.ORDER_SENT_FOR_APPROVAL_ROUTING_KEY),
                eq(event.getPayload()),
                any(MessagePostProcessor.class)
        );

        ArgumentCaptor<OutboxEventEntity> captor =
                ArgumentCaptor.forClass(OutboxEventEntity.class);

        verify(outboxEventRepository).save(captor.capture());

        OutboxEventEntity saved = captor.getValue();

        assertThat(saved.getStatus()).isEqualTo(OutboxEventStatus.PUBLISHED);
        assertThat(saved.getPublishedAt()).isNotNull();
        assertThat(saved.getErrorMessage()).isNull();
    }

    @Test
    void shouldMarkEventFailedWhenEventTypeIsUnknown() {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ORDER");
        event.setEventType("UnknownEvent");
        event.setPayload("{}");
        event.setTraceId("trace-1");
        event.setStatus(OutboxEventStatus.NEW);
        event.setCreatedAt(Instant.now());
        event.setRetryCount(0);

        when(outboxEventRepository.findTop20ByStatusOrderByCreatedAtAsc(OutboxEventStatus.NEW))
                .thenReturn(List.of(event));

        publisher.publishNewEvents();

        verify(rabbitTemplate, never()).convertAndSend(
                anyString(),
                anyString(),
                anyString(),
                any(MessagePostProcessor.class)
        );

        ArgumentCaptor<OutboxEventEntity> captor =
                ArgumentCaptor.forClass(OutboxEventEntity.class);

        verify(outboxEventRepository).save(captor.capture());

        OutboxEventEntity saved = captor.getValue();

        assertThat(saved.getStatus()).isEqualTo(OutboxEventStatus.FAILED);
        assertThat(saved.getRetryCount()).isEqualTo(1);
        assertThat(saved.getErrorMessage()).contains("Unknown event type");
    }
}
