package org.example.contracts.messaging;

public final class RabbitMqNames {

    private RabbitMqNames() {
    }

    public static final String EXCHANGE = "car-dealership.exchange";

    public static final String ORDER_SENT_FOR_APPROVAL_ROUTING_KEY = "order.sent-for-approval";

    public static final String STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE =
            "storage.order-sent-for-approval.queue";
}
