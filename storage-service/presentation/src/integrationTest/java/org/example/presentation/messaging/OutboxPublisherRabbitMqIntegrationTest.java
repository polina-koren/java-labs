package org.example.presentation.messaging;

import org.example.contracts.messaging.RabbitMqNames;
import org.example.infrastructure.entity.OutboxEventEntity;
import org.example.infrastructure.entity.OutboxEventStatus;
import org.example.infrastructure.repository.JpaOutboxEventRepository;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

@Testcontainers
public class OutboxPublisherRabbitMqIntegrationTest {

    @Container
    static final RabbitMQContainer rabbitMq =
            new RabbitMQContainer("rabbitmq:3.13-management");

    @Test
    void shouldPublishOrderApprovedEventToRabbitMqQueue() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(
                rabbitMq.getHost(),
                rabbitMq.getAmqpPort()
        );
        connectionFactory.setUsername(rabbitMq.getAdminUsername());
        connectionFactory.setPassword(rabbitMq.getAdminPassword());

        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);

        DirectExchange exchange = new DirectExchange(RabbitMqNames.EXCHANGE);
        Queue queue = QueueBuilder
                .durable(RabbitMqNames.ORDER_ORDER_APPROVED_QUEUE)
                .build();

        Binding binding = BindingBuilder
                .bind(queue)
                .to(exchange)
                .with(RabbitMqNames.ORDER_APPROVED_ROUTING_KEY);

        rabbitAdmin.declareExchange(exchange);
        rabbitAdmin.declareQueue(queue);
        rabbitAdmin.declareBinding(binding);

        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);

        JpaOutboxEventRepository repository = mock(JpaOutboxEventRepository.class);

        OutboxEventEntity event = new OutboxEventEntity();
        event.setId(UUID.randomUUID());
        event.setAggregateId(UUID.randomUUID());
        event.setAggregateType("ASSEMBLY_ORDER");
        event.setEventType("OrderApproved");
        event.setPayload("{\"orderId\":\"test-order\"}");
        event.setTraceId("trace-1");
        event.setStatus(OutboxEventStatus.NEW);
        event.setCreatedAt(Instant.now());
        event.setRetryCount(0);

        when(repository.findTop20ByStatusOrderByCreatedAtAsc(OutboxEventStatus.NEW))
                .thenReturn(List.of(event));

        OutboxPublisher publisher = new OutboxPublisher(repository, rabbitTemplate);

        publisher.publishNewEvents();

        Object received = rabbitTemplate.receiveAndConvert(
                RabbitMqNames.ORDER_ORDER_APPROVED_QUEUE,
                5000
        );

        assertThat(received).isNotNull();

        String receivedPayload;

        if (received instanceof byte[] bytes) {
            receivedPayload = new String(bytes, StandardCharsets.UTF_8);
        } else {
            receivedPayload = received.toString();
        }

        assertThat(receivedPayload).isEqualTo(event.getPayload());
        assertThat(event.getStatus()).isEqualTo(OutboxEventStatus.PUBLISHED);
        assertThat(event.getPublishedAt()).isNotNull();

        verify(repository).save(event);

        connectionFactory.destroy();
    }
}
