package org.example.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.domain.outbox.OutboxEventStatus;
import org.example.infrastructure.persistence.entity.OutboxEventEntity;
import org.example.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final JpaOutboxEventRepository outboxEventRepository;

    private final ObjectMapper objectMapper;

    public void saveEvent(
            UUID aggregateId,
            String aggregateType,
            String eventType,
            Object payload,
            String traceId
    ) {
        OutboxEventEntity entity = new OutboxEventEntity();

        entity.setId(UUID.randomUUID());
        entity.setAggregateId(aggregateId);
        entity.setAggregateType(aggregateType);
        entity.setEventType(eventType);
        entity.setPayload(toJson(payload));
        entity.setTraceId(traceId);
        entity.setStatus(OutboxEventStatus.NEW);
        entity.setRetryCount(0);

        outboxEventRepository.save(entity);
    }

    private String toJson(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Failed to serialize outbox event", exception);
        }
    }
}
