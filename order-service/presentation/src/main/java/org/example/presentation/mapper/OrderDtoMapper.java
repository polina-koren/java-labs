package org.example.presentation.mapper;

import org.example.domain.order.CustomOrder;
import org.example.domain.order.Order;
import org.example.domain.order.StockOrder;
import org.example.presentation.dto.OrderResponseDto;
import org.springframework.stereotype.Component;

@Component
public class OrderDtoMapper {

    public OrderResponseDto toDto(Order order) {

        String managerId = order.getManagerId();

        if (order instanceof StockOrder stockOrder) {
            return new OrderResponseDto(
                    stockOrder.getId(),
                    "STOCK",
                    stockOrder.getOwnerId(),
                    managerId,
                    stockOrder.getCarId(),
                    null,
                    stockOrder.getStatus().name(),
                    stockOrder.getCreatedAt()
            );
        }

        if (order instanceof CustomOrder customOrder) {
            return new OrderResponseDto(
                    customOrder.getId(),
                    "CUSTOM",
                    customOrder.getOwnerId(),
                    managerId,
                    null,
                    customOrder.getConfigurationModelId().toString(),
                    customOrder.getStatus().name(),
                    customOrder.getCreatedAt()
            );
        }

        throw new IllegalStateException("Unknown order type");
    }
}
