package org.example.domain.assembly;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Getter
public class AssemblyOrder {

    private final UUID id;

    private final UUID sourceOrderId;

    private final SourceOrderType sourceOrderType;

    private final UUID carId;

    private final UUID carModelId;

    private final Set<UUID> requiredComponentIds;

    private final String warehouseEmployeeId;

    private AssemblyOrderStatus status;

    private final Instant createdAt;

    private Instant updatedAt;

    private boolean removed;

    public AssemblyOrder(UUID id, UUID sourceOrderId, SourceOrderType sourceOrderType, UUID carId,
                         UUID carModelId, Set<UUID> requiredComponentIds, String warehouseEmployeeId,
                         AssemblyOrderStatus status, Instant createdAt, Instant updatedAt, boolean removed)
    {

        if (id == null) {
            throw new IllegalArgumentException("Assembly order id cannot be null");
        }

        if (sourceOrderId == null) {
            throw new IllegalArgumentException("Assembly order source order id cannot be null");
        }

        if (sourceOrderType == null) {
            throw new IllegalArgumentException("Assembly order source order type cannot be null");
        }

        this.id = id;
        this.sourceOrderId = sourceOrderId;
        this.sourceOrderType = sourceOrderType;
        this.carId = carId;
        this.carModelId = carModelId;
        this.requiredComponentIds = requiredComponentIds;
        this.warehouseEmployeeId = warehouseEmployeeId;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.removed = removed;
    }

    public void markAssembled() {
        if (status != AssemblyOrderStatus.CREATED) {
            throw new IllegalStateException("Assembly order cannot be assembled");
        }

        status = AssemblyOrderStatus.ASSEMBLED;
        updatedAt = Instant.now();
    }

    public void markFailed() {
        if (status != AssemblyOrderStatus.CREATED) {
            throw new IllegalStateException("Assembly order cannot be failed");
        }

        status = AssemblyOrderStatus.FAIL;
        updatedAt = Instant.now();
    }

    public void remove() {
        removed = true;
        updatedAt = Instant.now();
    }
}
