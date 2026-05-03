package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.outbox.OutboxEventStatus;
import org.example.infrastructure.persistence.repository.JpaOutboxEventRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private final JpaOutboxEventRepository outboxEventRepository;

    private final OutboxEventPublishingService outboxEventPublishingService;

    public void publishPendingEvents() {
        outboxEventRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxEventStatus.NEW)
                .forEach(event -> outboxEventPublishingService.publishEvent(event.getId()));
    }
}
