package org.example.application.messaging;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.outbox.publisher.transport",
        havingValue = "console",
        matchIfMissing = true
)
public class ConsoleOutboxMessagePublisher implements OutboxMessagePublisher {

    @Override
    public void publish(String eventType, String payload, String traceId) {
        System.out.println("""
                Outbox event published:
                eventType=%s
                traceId=%s
                payload=%s
                """.formatted(eventType, traceId, payload));
    }
}
