package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.Order;
import org.example.domain.order.StockOrder;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.OrderEntity;
import org.example.infrastructure.persistence.mapper.CarConfigurationModelMapper;
import org.example.infrastructure.persistence.mapper.CarMapper;
import org.example.infrastructure.persistence.mapper.OrderMapper;
import org.example.infrastructure.persistence.mapper.UserMapper;
import org.example.infrastructure.persistence.repository.JpaCarConfigurationModelReporitory;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.example.infrastructure.persistence.repository.JpaOrderRepository;
import org.example.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final JpaOrderRepository orderRepository;

    private final JpaCarRepository carRepository;

    private final JpaUserRepository userRepository;

    private final JpaCarConfigurationModelReporitory configurationModelRepository;

    private final CarMapper carMapper;

    private final UserMapper userMapper;

    private final OrderMapper orderMapper;

    private final CarConfigurationModelMapper configurationModelMapper;

    public StockOrder createStockOrder(User user, UUID carId) {

        CarEntity carEntity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(carEntity);

        if (!car.isAvailable()) {
            throw new IllegalStateException("Car is not available");
        }

        StockOrder order = new StockOrder(UUID.randomUUID(), user, car);
        order.assignManager(selectManager());
        order.moveToAwaitingPayment();

        car.makeUnavailable();
        carRepository.save(carMapper.toEntity(car));

        OrderEntity saved = orderRepository.save(orderMapper.toEntity(order));
        return (StockOrder) orderMapper.toDomain(saved);
    }

    public CustomOrder createCustomOrder(User user, UUID configurationModelId) {

        CarConfigurationModel model = configurationModelRepository.findById(configurationModelId)
                .map(configurationModelMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Configuration model not found"));

        CarConfiguration configuration = new CarConfiguration(model);

        CustomOrder order = new CustomOrder(UUID.randomUUID(), user, configuration);

        order.assignManager(selectManager());
        order.approveByWarehouse();
        order.moveToAwaitingPayment();

        OrderEntity saved = orderRepository.save(orderMapper.toEntity(order));
        return (CustomOrder) orderMapper.toDomain(saved);
    }

    public void assignManager(UUID orderId, User user) {

        Order order = getOrder(orderId);
        order.assignManager(user);
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void payStockOrder(UUID orderId) {

        StockOrder order = getStockOrder(orderId);
        order.pay();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void markStockOrderReadyForDelivery(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void completeStockOrder(UUID orderId) {

        StockOrder order = getStockOrder(orderId);
        order.complete();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void cancelStockOrder(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.cancel();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void payCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.pay();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void moveCustomOrderToAwaitingCarDelivery(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.moveToAwaitingCarDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void markCustomOrderReadyForDelivery(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void completeCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.complete();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public void cancelCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.cancel();
        orderRepository.save(orderMapper.toEntity(order));
    }

    public List<Order> getAllOrders() {

        return orderRepository.findAll().stream()
                .map(orderMapper::toDomain)
                .toList();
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

    private User selectManager() {

        return userRepository.findAllByRole(UserRole.MANAGER).stream()
                .map(userMapper::toDomain)
                .min(Comparator.comparing(User::getFullName))
                .orElseThrow(() -> new IllegalStateException("No managers available"));
    }
}
