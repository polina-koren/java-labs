package org.example.presentation.dto;

import lombok.Data;
import org.example.domain.assembly.AssemblyOrderStatus;

import java.util.Set;
import java.util.UUID;

@Data
public class AssemblyOrderUpdateRequestDto {

    private UUID carId;

    private UUID carModelId;

    private Set<UUID> requiredComponentIds;

    private String warehouseEmployeeId;

    private AssemblyOrderStatus status;
}
