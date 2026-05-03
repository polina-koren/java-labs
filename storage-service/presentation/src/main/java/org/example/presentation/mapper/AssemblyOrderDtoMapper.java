package org.example.presentation.mapper;

import org.example.domain.assembly.AssemblyOrder;
import org.example.presentation.dto.AssemblyOrderResponseDto;
import org.springframework.stereotype.Component;

@Component
public class AssemblyOrderDtoMapper {

    public AssemblyOrderResponseDto toDto(AssemblyOrder order) {
        return new AssemblyOrderResponseDto(
                order.getId(),
                order.getSourceOrderId(),
                order.getSourceOrderType(),
                order.getCarId(),
                order.getCarModelId(),
                order.getRequiredComponentIds(),
                order.getWarehouseEmployeeId(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt(),
                order.isRemoved()
        );
    }
}
