package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.security.CurrentUserProvider;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.Order;
import org.example.domain.order.StockOrder;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.OrderEntity;
import org.example.infrastructure.persistence.mapper.CarConfigurationModelMapper;
import org.example.infrastructure.persistence.mapper.CarMapper;
import org.example.infrastructure.persistence.mapper.OrderMapper;
import org.example.infrastructure.persistence.repository.JpaCarConfigurationModelReporitory;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.example.infrastructure.persistence.repository.JpaOrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final JpaOrderRepository orderRepository;

    private final JpaCarRepository carRepository;

    private final JpaCarConfigurationModelReporitory configurationModelRepository;

    private final CarMapper carMapper;

    private final OrderMapper orderMapper;

    private final CarConfigurationModelMapper configurationModelMapper;

    private final CurrentUserProvider currentUserProvider;

    private final AuthorizationService authorizationService;

    public StockOrder createStockOrder(UUID carId) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        String userId = currentUserProvider.getCurrentUserId();

        CarEntity carEntity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(carEntity);

        if (!car.isAvailable()) {
            throw new IllegalStateException("Car is not available");
        }

        StockOrder order = new StockOrder(UUID.randomUUID(), userId, car);

        car.makeUnavailable();
        carRepository.save(carMapper.toEntity(car));

        OrderEntity saved = orderRepository.save(orderMapper.toEntity(order));
        return (StockOrder) orderMapper.toDomain(saved);
    }

    public CustomOrder createCustomOrder(UUID configurationModelId) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        String userId = currentUserProvider.getCurrentUserId();

        CarConfigurationModel model = configurationModelRepository.findById(configurationModelId)
                .map(configurationModelMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Configuration model not found"));

        CarConfiguration configuration = new CarConfiguration(model);

        CustomOrder order = new CustomOrder(UUID.randomUUID(), userId, configuration);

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

    public void payStockOrder(UUID orderId) {

        StockOrder order = getStockOrder(orderId);

        authorizationService.checkOwner(order.getOwnerId());

        order.pay();
        orderRepository.save(orderMapper.toEntity(order));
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

    public void payCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);

        authorizationService.checkOwner(order.getOwnerId());

        order.pay();
        orderRepository.save(orderMapper.toEntity(order));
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
}
