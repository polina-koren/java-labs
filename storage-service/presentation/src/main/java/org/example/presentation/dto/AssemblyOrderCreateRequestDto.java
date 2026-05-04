package org.example.presentation.dto;

import lombok.Data;
import org.example.domain.assembly.SourceOrderType;

import java.util.Set;
import java.util.UUID;

@Data
public class AssemblyOrderCreateRequestDto {

    private UUID sourceOrderId;

    private SourceOrderType sourceOrderType;

    private UUID carId;

    private UUID carModelId;

    private Set<UUID> requiredComponentIds;

    private String warehouseEmployeeId;
}
