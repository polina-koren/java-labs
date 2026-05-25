package org.example.presentation.messaging;

import org.example.contracts.messaging.RabbitMqNames;
import org.example.infrastructure.entity.OutboxEventEntity;
import org.example.infrastructure.entity.OutboxEventStatus;
import org.example.infrastructure.repository.JpaOutboxEventRepository;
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
    void shouldPublishOrderApprovedAndMarkEventPublished() {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ASSEMBLY_ORDER");
        event.setEventType("OrderApproved");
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
                eq(RabbitMqNames.ORDER_APPROVED_ROUTING_KEY),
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
    void shouldPublishOrderRejectedAndMarkEventPublished() {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ASSEMBLY_ORDER");
        event.setEventType("OrderRejected");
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
                eq(RabbitMqNames.ORDER_REJECTED_ROUTING_KEY),
                eq(event.getPayload()),
                any(MessagePostProcessor.class)
        );

        verify(outboxEventRepository).save(event);

        assertThat(event.getStatus()).isEqualTo(OutboxEventStatus.PUBLISHED);
        assertThat(event.getPublishedAt()).isNotNull();
        assertThat(event.getErrorMessage()).isNull();
    }

    @Test
    void shouldMarkEventFailedWhenEventTypeIsUnknown() {
        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ASSEMBLY_ORDER");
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

        verify(outboxEventRepository).save(event);

        assertThat(event.getStatus()).isEqualTo(OutboxEventStatus.FAILED);
        assertThat(event.getRetryCount()).isEqualTo(1);
        assertThat(event.getErrorMessage()).contains("Unknown event type");
    }
}
