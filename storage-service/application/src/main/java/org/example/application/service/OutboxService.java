package org.example.application.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.example.infrastructure.entity.OutboxEventEntity;
import org.example.infrastructure.entity.OutboxEventStatus;
import org.example.infrastructure.repository.JpaOutboxEventRepository;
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
        try {
            OutboxEventEntity entity = new OutboxEventEntity();
            entity.setAggregateId(aggregateId);
            entity.setAggregateType(aggregateType);
            entity.setEventType(eventType);
            entity.setPayload(objectMapper.writeValueAsString(payload));
            entity.setTraceId(traceId);
            entity.setStatus(OutboxEventStatus.NEW);
            entity.setRetryCount(0);

            outboxEventRepository.save(entity);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize outbox event", e);
        }
    }
}
