package org.example.contracts.messaging;

public final class RabbitMqNames {

    private RabbitMqNames() {
    }

    public static final String EXCHANGE = "car-dealership.exchange";

    public static final String ORDER_SENT_FOR_APPROVAL_ROUTING_KEY = "order.sent-for-approval";

    public static final String STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE =
            "storage.order-sent-for-approval.queue";

    public static final String ORDER_APPROVED_ROUTING_KEY = "order.approved";
    public static final String ORDER_REJECTED_ROUTING_KEY = "order.rejected";

    public static final String ORDER_ORDER_APPROVED_QUEUE = "order.order-approved.queue";
    public static final String ORDER_ORDER_REJECTED_QUEUE = "order.order-rejected.queue";
}
