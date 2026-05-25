package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.security.CurrentUserProvider;
import org.example.contracts.order.OrderSentForApprovalEvent;
import org.example.contracts.order.OrderType;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.Order;
import org.example.domain.order.StockOrder;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.OrderEntity;
import org.example.infrastructure.persistence.mapper.OrderMapper;
import org.example.infrastructure.persistence.repository.JpaOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final JpaOrderRepository orderRepository;

    private final OrderMapper orderMapper;

    private final CurrentUserProvider currentUserProvider;

    private final AuthorizationService authorizationService;

    private final OutboxService outboxService;

    public StockOrder createStockOrder(UUID carId) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        String userId = currentUserProvider.getCurrentUserId();

        StockOrder order = new StockOrder(UUID.randomUUID(), userId, carId);

        OrderEntity saved = orderRepository.save(orderMapper.toEntity(order));
        return (StockOrder) orderMapper.toDomain(saved);
    }

    public CustomOrder createCustomOrder(UUID configurationModelId, Set<UUID> selectedOptionIds) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        String userId = currentUserProvider.getCurrentUserId();

        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                userId,
                configurationModelId,
                selectedOptionIds == null ?  Set.of() : selectedOptionIds
                );

        OrderEntity saved = orderRepository.save(orderMapper.toEntity(order));
        return (CustomOrder) orderMapper.toDomain(saved);
    }

    public void assignManager(UUID orderId, String managerId) {

        authorizationService.checkRole(UserRole.ADMIN);

        if (managerId == null || managerId.isBlank()) {
            throw new IllegalArgumentException("Manager id cannot be empty");
        }

        Order order = getOrder(orderId);

        order.assignManager(managerId);

        if (order instanceof StockOrder stockOrder) {
            stockOrder.moveToAwaitingPayment();
        }

        if (order instanceof CustomOrder customOrder) {
            customOrder.moveToAwaitingPayment();
        }

        orderRepository.save(orderMapper.toEntity(order));
    }

    @Transactional
    public void payStockOrder(UUID orderId) {

        StockOrder order = getStockOrder(orderId);

        authorizationService.checkOwner(order.getOwnerId());

        order.pay();
        orderRepository.save(orderMapper.toEntity(order));

        UUID eventId = UUID.randomUUID();
        String traceId = UUID.randomUUID().toString();

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                eventId,
                order.getId(),
                OrderType.STOCK,
                order.getCarId(),
                null,
                Set.of(),
                traceId
        );

        outboxService.saveEvent(
                order.getId(),
                "ORDER",
                "OrderSentForApproval",
                event,
                traceId
        );
    }

    public void markStockOrderReadyForDelivery(UUID orderId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        StockOrder order = getStockOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void completeStockOrder(UUID orderId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.MANAGER);

        StockOrder order = getStockOrder(orderId);
        order.complete();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void cancelStockOrder(UUID orderId) {

        StockOrder order = getStockOrder(orderId);

        authorizationService.checkOwnerOrRole(
                order.getOwnerId(),
                UserRole.ADMIN,
                UserRole.MANAGER
        );

        order.cancel();
        orderRepository.save(orderMapper.toEntity(order));
    }

    @Transactional
    public void payCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);

        authorizationService.checkOwner(order.getOwnerId());

        order.pay();
        orderRepository.save(orderMapper.toEntity(order));

        UUID eventId = UUID.randomUUID();
        String traceId = UUID.randomUUID().toString();

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                eventId,
                order.getId(),
                OrderType.CUSTOM,
                null,
                order.getConfigurationModelId(),
                order.getSelectedOptionIds(),
                traceId
        );

        outboxService.saveEvent(
                order.getId(),
                "ORDER",
                "OrderSentForApproval",
                event,
                traceId
        );
    }

    public void moveCustomOrderToAwaitingCarDelivery(UUID orderId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.MANAGER);

        CustomOrder order = getCustomOrder(orderId);
        order.moveToAwaitingCarDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void markCustomOrderReadyForDelivery(UUID orderId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        CustomOrder order = getCustomOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void completeCustomOrder(UUID orderId) {

        authorizationService.checkRole(UserRole.ADMIN, UserRole.MANAGER);

        CustomOrder order = getCustomOrder(orderId);
        order.complete();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void cancelCustomOrder(UUID orderId) {

        CustomOrder order = getCustomOrder(orderId);

        authorizationService.checkOwnerOrRole(
                order.getOwnerId(),
                UserRole.ADMIN,
                UserRole.MANAGER
        );

        order.cancel();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public List<Order> getAllOrders() {

        if (authorizationService.hasRole(UserRole.ADMIN) || authorizationService.hasRole(UserRole.MANAGER)) {
            return orderRepository.findAll().stream()
                    .map(orderMapper::toDomain)
                    .toList();
        }

        authorizationService.checkRole(UserRole.USER);

        String ownerId = currentUserProvider.getCurrentUserId();

        return orderRepository.findAllByOwnerId(ownerId).stream()
                .map(orderMapper::toDomain)
                .toList();
    }

    public Order getOrderById(UUID orderId) {

        Order order = getOrder(orderId);

        authorizationService.checkOwnerOrRole(
                order.getOwnerId(),
                UserRole.ADMIN,
                UserRole.MANAGER
        );

        return order;
    }

    public String getOwnerId(UUID orderId) {
        return getOrder(orderId).getOwnerId();
    }

    private Order getOrder(UUID orderId) {

        return orderRepository.findById(orderId)
                .map(orderMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));
    }

    private StockOrder getStockOrder(UUID orderId) {

        Order order = getOrder(orderId);
        if (!(order instanceof StockOrder stockOrder)) {
            throw new IllegalStateException("Order is not a stock order");
        }
        return stockOrder;
    }

    private CustomOrder getCustomOrder(UUID orderId) {

        Order order = getOrder(orderId);
        if (!(order instanceof CustomOrder customOrder)) {
            throw new IllegalStateException("Order is not a custom order");
        }
        return customOrder;
    }

    @Transactional
    public void approveAfterAssembly(UUID orderId) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Order order = orderMapper.toDomain(entity);

        if (order instanceof StockOrder stockOrder) {
            stockOrder.markReadyForDelivery();
            orderRepository.save(orderMapper.toEntity(stockOrder));
            return;
        }

        if (order instanceof CustomOrder customOrder) {
            customOrder.markReadyForDelivery();
            orderRepository.save(orderMapper.toEntity(customOrder));
            return;
        }

        throw new IllegalStateException("Unknown order type");
    }

    @Transactional
    public void rejectAfterAssembly(UUID orderId) {
        OrderEntity entity = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        Order order = orderMapper.toDomain(entity);

        if (order instanceof StockOrder stockOrder) {
            stockOrder.cancel();
            orderRepository.save(orderMapper.toEntity(stockOrder));
            return;
        }

        if (order instanceof CustomOrder customOrder) {
            customOrder.cancel();
            orderRepository.save(orderMapper.toEntity(customOrder));
            return;
        }

        throw new IllegalStateException("Unknown order type");
    }
}
