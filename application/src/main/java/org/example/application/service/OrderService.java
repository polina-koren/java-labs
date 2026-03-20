package org.example.application.service;

import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.CarConfiguration;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.Order;
import org.example.domain.order.StockOrder;
import org.example.application.repository.CarRepository;
import org.example.application.repository.OrderRepository;
import org.example.application.repository.UserRepository;
import org.example.domain.user.User;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepository;
    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            CarRepository carRepository, UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    public StockOrder createStockOrder(User user, UUID carId) {

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        if (!car.isAvailable()) {
            throw new IllegalStateException("Car is not available");
        }

        StockOrder order = new StockOrder(UUID.randomUUID(), user, car);
        order.assignManager(selectManager());
        order.moveToAwaitingPayment();

        car.setAvailable(false);
        carRepository.save(car);

        return (StockOrder) orderRepository.save(order);
    }

    public CustomOrder createCustomOrder(User user, CarConfiguration configuration) {

        CustomOrder order = new CustomOrder(UUID.randomUUID(), user, configuration);
        order.assignManager(selectManager());
        order.approveByWarehouse();
        order.moveToAwaitingPayment();
        return (CustomOrder) orderRepository.save(order);
    }

    public void assignManager(UUID orderId, User user) {

        Order order = getOrder(orderId);
        order.assignManager(user);
        orderRepository.save(order);
    }

    public void payStockOrder(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.pay();
        orderRepository.save(order);
    }

    public void markStockOrderReadyForDelivery(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(order);
    }

    public void completeStockOrder(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.complete();
        orderRepository.save(order);
    }

    public void cancelStockOrder(UUID orderId) {
        StockOrder order = getStockOrder(orderId);
        order.cancel();
        orderRepository.save(order);
    }

    public void payCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.pay();
        orderRepository.save(order);
    }

    public void moveCustomOrderToAwaitingCarDelivery(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.moveToAwaitingCarDelivery();
        orderRepository.save(order);
    }

    public void markCustomOrderReadyForDelivery(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.markReadyForDelivery();
        orderRepository.save(order);
    }

    public void completeCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.complete();
        orderRepository.save(order);
    }

    public void cancelCustomOrder(UUID orderId) {
        CustomOrder order = getCustomOrder(orderId);
        order.cancel();
        orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    private Order getOrder(UUID orderId) {
        return orderRepository.findById(orderId)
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
        return userRepository.findAllManagers().stream()
                .min(Comparator.comparing(User::getFullName))
                .orElseThrow(() -> new IllegalStateException("No managers available for order assignment"));
    }
}
