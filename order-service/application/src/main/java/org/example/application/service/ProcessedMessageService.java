package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.infrastructure.persistence.entity.ProcessedMessageEntity;
import org.example.infrastructure.persistence.repository.JpaProcessedMessageRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProcessedMessageService {

    private final JpaProcessedMessageRepository processedMessageRepository;

    public boolean isProcessed(UUID eventId) {
        return processedMessageRepository.existsById(eventId);
    }

    public void markProcessed(UUID eventId, String eventType) {
        ProcessedMessageEntity entity = new ProcessedMessageEntity();
        entity.setId(eventId);
        entity.setEventType(eventType);
        entity.setProcessedAt(Instant.now());

        processedMessageRepository.save(entity);
    }
}
