package org.example.domain.order;

import lombok.Getter;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CustomOrder extends Order {

    @Getter
    private final UUID configurationModelId;

    @Getter
    private final Set<UUID> selectedOptionIds;

    @Getter
    private CustomOrderStatus status;

    public CustomOrder(UUID id, String ownerId, UUID configurationModelId, Set<UUID> selectedOptionIds) {
        super(id, ownerId);

        if (configurationModelId == null) {
            throw new IllegalArgumentException("Configuration cannot be null");
        }

        this.configurationModelId = configurationModelId;
        this.selectedOptionIds = selectedOptionIds == null
                ? new HashSet<>()
                : new HashSet<>(selectedOptionIds);

        this.status = CustomOrderStatus.CREATED;
    }

    public UUID getConfiguration() { return configurationModelId; }

    public void approveByWarehouse() {
        if (status != CustomOrderStatus.CREATED) {
            throw new IllegalStateException("Custom order cannot be approved by warehouse");
        }
        status = CustomOrderStatus.APPROVED_BY_WAREHOUSE;
    }

    public void moveToAwaitingPayment() {
        if (status != CustomOrderStatus.APPROVED_BY_WAREHOUSE) {
            throw new IllegalStateException("Custom order cannot move to awaiting payment");
        }
        status = CustomOrderStatus.AWAITING_PAYMENT;
    }

    public void pay() {
        if (status != CustomOrderStatus.AWAITING_PAYMENT) {
            throw new IllegalStateException("Custom order cannot be paid");
        }
        status = CustomOrderStatus.PAID;
    }

    public void moveToAwaitingCarDelivery() {
        if (status != CustomOrderStatus.PAID) {
            throw new IllegalStateException("Custom order cannot move to awaiting car delivery");
        }
        status = CustomOrderStatus.AWAITING_CAR_DELIVERY;
    }

    public void markReadyForDelivery() {
        if (status != CustomOrderStatus.AWAITING_CAR_DELIVERY) {
            throw new IllegalStateException("Custom order cannot be marked ready for delivery");
        }
        status = CustomOrderStatus.READY_FOR_DELIVERY;
    }

    public void complete() {
        if (status != CustomOrderStatus.READY_FOR_DELIVERY) {
            throw new IllegalStateException("Custom order cannot be completed");
        }
        status = CustomOrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == CustomOrderStatus.COMPLETED) {
            throw new IllegalStateException("Completed custom order cannot be cancelled");
        }
        status = CustomOrderStatus.CANCELLED;
    }
}
