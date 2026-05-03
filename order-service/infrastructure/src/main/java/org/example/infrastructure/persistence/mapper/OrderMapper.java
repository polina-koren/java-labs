package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.order.*;
import org.example.infrastructure.persistence.entity.*;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    public OrderEntity toEntity(Order order) {
        if (order instanceof StockOrder stockOrder) {
            return toStockOrderEntity(stockOrder);
        }

        if (order instanceof CustomOrder customOrder) {
            return toCustomOrderEntity(customOrder);
        }

        throw new IllegalArgumentException("Unsupported order type: " + order.getClass().getName());
    }

    public Order toDomain(OrderEntity entity) {
        if (entity instanceof StockOrderEntity stockOrderEntity) {
            return toStockOrderDomain(stockOrderEntity);
        }

        if (entity instanceof CustomOrderEntity customOrderEntity) {
            return toCustomOrderDomain(customOrderEntity);
        }

        throw new IllegalArgumentException("Unsupported order entity type: " + entity.getClass().getName());
    }

    private StockOrderEntity toStockOrderEntity(StockOrder order) {

        StockOrderEntity entity = new StockOrderEntity();

        entity.setId(order.getId());
        entity.setOwnerId(order.getOwnerId());
        entity.setManagerId(order.getManagerId());
        entity.setCarId(order.getCarId());
        entity.setStatus(order.getStatus());

        return entity;
    }

    private CustomOrderEntity toCustomOrderEntity(CustomOrder order) {

        CustomOrderEntity entity = new CustomOrderEntity();

        entity.setId(order.getId());
        entity.setOwnerId(order.getOwnerId());
        entity.setManagerId(order.getManagerId());
        entity.setConfigurationModelId(order.getConfigurationModelId());
        entity.setSelectedOptionIds(new HashSet<>(order.getSelectedOptionIds()));
        entity.setStatus(order.getStatus());

        return entity;
    }

    private StockOrder toStockOrderDomain(StockOrderEntity entity) {

        StockOrder order = new StockOrder(
                entity.getId(),
                entity.getOwnerId(),
                entity.getCarId()
        );

        if (entity.getManagerId() != null && !entity.getManagerId().isBlank()) {
            order.assignManager(entity.getManagerId());
        }

        restoreStockOrderStatus(order, entity.getStatus());

        return order;
    }

    private CustomOrder toCustomOrderDomain(CustomOrderEntity entity) {

        CustomOrder order = new CustomOrder(
                entity.getId(),
                entity.getOwnerId(),
                entity.getConfigurationModelId(),
                entity.getSelectedOptionIds()
        );

        if (entity.getManagerId() != null && !entity.getManagerId().isBlank()) {
            order.assignManager(entity.getManagerId());
        }

        restoreCustomOrderStatus(order, entity.getStatus());

        return order;
    }

    private void restoreStockOrderStatus(StockOrder order, StockOrderStatus status) {
        if (status == null || status == StockOrderStatus.CREATED || status == StockOrderStatus.APPROVED_BY_MANAGER) {
            return;
        }

        if (status == StockOrderStatus.AWAITING_PAYMENT) {
            order.moveToAwaitingPayment();
            return;
        }

        if (status == StockOrderStatus.PAID) {
            order.moveToAwaitingPayment();
            order.pay();
            return;
        }

        if (status == StockOrderStatus.READY_FOR_DELIVERY) {
            order.moveToAwaitingPayment();
            order.pay();
            order.markReadyForDelivery();
            return;
        }

        if (status == StockOrderStatus.COMPLETED) {
            order.moveToAwaitingPayment();
            order.pay();
            order.markReadyForDelivery();
            order.complete();
            return;
        }

        if (status == StockOrderStatus.CANCELLED) {
            order.cancel();
        }
    }

    private void restoreCustomOrderStatus(CustomOrder order, CustomOrderStatus status) {
        if (status == null || status == CustomOrderStatus.CREATED) {
            return;
        }

        if (status == CustomOrderStatus.APPROVED_BY_WAREHOUSE) {
            order.approveByWarehouse();
            return;
        }

        if (status == CustomOrderStatus.AWAITING_PAYMENT) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            return;
        }

        if (status == CustomOrderStatus.PAID) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            return;
        }

        if (status == CustomOrderStatus.AWAITING_CAR_DELIVERY) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            return;
        }

        if (status == CustomOrderStatus.READY_FOR_DELIVERY) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            order.markReadyForDelivery();
            return;
        }

        if (status == CustomOrderStatus.COMPLETED) {
            order.approveByWarehouse();
            order.moveToAwaitingPayment();
            order.pay();
            order.moveToAwaitingCarDelivery();
            order.markReadyForDelivery();
            order.complete();
            return;
        }

        if (status == CustomOrderStatus.CANCELLED) {
            order.cancel();
        }
    }
}