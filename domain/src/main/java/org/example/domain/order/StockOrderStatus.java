package org.example.domain.order;

public enum StockOrderStatus {
    CREATED,
    APPROVED_BY_MANAGER,
    AWAITING_PAYMENT,
    PAID,
    READY_FOR_DELIVERY,
    COMPLETED,
    CANCELLED
}
