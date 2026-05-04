package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.assembly.SourceOrderType;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AssemblyOrderResponseDto {

    private UUID id;

    private UUID sourceOrderId;

    private SourceOrderType sourceOrderType;

    private UUID carId;

    private UUID carModelId;

    private Set<UUID> requiredComponentIds;

    private String warehouseEmployeeId;

    private AssemblyOrderStatus status;

    private Instant createdAt;

    private Instant updatedAt;

    private boolean removed;
}
