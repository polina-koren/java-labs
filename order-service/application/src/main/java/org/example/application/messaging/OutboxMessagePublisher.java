package org.example.application.messaging;

public interface OutboxMessagePublisher {

    void publish(String eventType, String payload, String traceId);
}
