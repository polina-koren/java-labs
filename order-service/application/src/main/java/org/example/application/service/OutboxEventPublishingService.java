package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.messaging.OutboxMessagePublisher;
import org.example.domain.outbox.OutboxEventStatus;
import org.example.infrastructure.persistence.entity.OutboxEventEntity;
import org.example.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OutboxEventPublishingService {

    private static final int MAX_RETRY_COUNT = 3;

    private static final int MAX_ERROR_MESSAGE_LENGTH = 1000;

    private final JpaOutboxEventRepository outboxEventRepository;

    private final OutboxMessagePublisher outboxMessagePublisher;

    @Transactional
    public void publishEvent(UUID eventId) {
        OutboxEventEntity event = outboxEventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalStateException("Outbox event not found: " + eventId));

        if (event.getStatus() != OutboxEventStatus.NEW) {
            return;
        }

        try {
            outboxMessagePublisher.publish(
                    event.getEventType(),
                    event.getPayload(),
                    event.getTraceId()
            );

            event.setStatus(OutboxEventStatus.PUBLISHED);
            event.setPublishedAt(Instant.now());
            event.setErrorMessage(null);
        } catch (Exception exception) {
            int retryCount = event.getRetryCount() + 1;

            event.setRetryCount(retryCount);
            event.setErrorMessage(trimErrorMessage(exception.getMessage()));

            if (retryCount >= MAX_RETRY_COUNT) {
                event.setStatus(OutboxEventStatus.FAILED);
            } else {
                event.setStatus(OutboxEventStatus.NEW);
            }
        }
    }

    private String trimErrorMessage(String message) {
        if (message == null) {
            return "Unknown error";
        }

        if (message.length() <= MAX_ERROR_MESSAGE_LENGTH) {
            return message;
        }

        return message.substring(0, MAX_ERROR_MESSAGE_LENGTH);
    }
}
