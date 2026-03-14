package org.example.domain.order;

public enum CustomOrderStatus {
    CREATED,
    APPROVED_BY_WAREHOUSE,
    AWAITING_PAYMENT,
    PAID,
    AWAITING_CAR_DELIVERY,
    READY_FOR_DELIVERY,
    COMPLETED,
    CANCELLED
}
