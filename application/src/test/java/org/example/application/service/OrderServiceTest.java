package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.*;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.CustomOrderStatus;
import org.example.domain.order.StockOrder;
import org.example.domain.order.StockOrderStatus;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.InMemoryCarRepository;
import org.example.infrastructure.persistence.InMemoryOrderRepository;
import org.example.infrastructure.persistence.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {

    private InMemoryOrderRepository orderRepository;
    private InMemoryCarRepository carRepository;
    private InMemoryUserRepository userRepository;
    private OrderService orderService;

    private User client;
    private User alexManager;
    private User borisManager;
    private Car stockCar;

    @BeforeEach
    void setUp() {
        orderRepository = new InMemoryOrderRepository();
        carRepository = new InMemoryCarRepository();
        userRepository = new InMemoryUserRepository();
        orderService = new OrderService(orderRepository, carRepository, userRepository);

        client = new User(UUID.randomUUID(), "Ivan Client", UserRole.CLIENT);
        alexManager = new User(UUID.randomUUID(), "Alex Manager", UserRole.MANAGER);
        borisManager = new User(UUID.randomUUID(), "Boris Manager", UserRole.MANAGER);

        userRepository.save(borisManager);
        userRepository.save(alexManager);

        Brand brand = new Brand(UUID.randomUUID(), "BMW");
        CarModel model = new CarModel(
                UUID.randomUUID(), brand, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));
        stockCar = new Car(UUID.randomUUID(), model, "Black", true, true);
        carRepository.save(stockCar);
    }

    @Test
    void createStockOrderShouldAssignManagerMoveStatusAndMakeCarUnavailable() {
        StockOrder order = orderService.createStockOrder(client, stockCar.getId());

        assertEquals(StockOrderStatus.AWAITING_PAYMENT, order.getStatus());
        assertEquals("Alex Manager", order.getManager().getFullName());
        assertFalse(carRepository.findById(stockCar.getId()).orElseThrow().isAvailable());
        assertEquals(1, orderRepository.findAll().size());
    }

    @Test
    void createStockOrderShouldThrowWhenCarDoesNotExist() {
        assertThrows(IllegalArgumentException.class, () -> orderService.createStockOrder(client, UUID.randomUUID()));
    }

    @Test
    void createStockOrderShouldThrowWhenCarIsUnavailable() {
        stockCar.setAvailable(false);
        carRepository.save(stockCar);

        assertThrows(IllegalStateException.class, () -> orderService.createStockOrder(client, stockCar.getId()));
    }

    @Test
    void createCustomOrderShouldAssignManagerAndMoveToAwaitingPayment() {
        CarConfiguration configuration = createConfiguration();

        CustomOrder order = orderService.createCustomOrder(client, configuration);

        assertEquals(CustomOrderStatus.AWAITING_PAYMENT, order.getStatus());
        assertEquals("Alex Manager", order.getManager().getFullName());
        assertEquals(1, orderRepository.findAll().stream().filter(CustomOrder.class::isInstance).count());
    }

    @Test
    void stockOrderLifecycleShouldMoveThroughStatuses() {
        StockOrder order = orderService.createStockOrder(client, stockCar.getId());

        orderService.payStockOrder(order.getId());
        assertEquals(StockOrderStatus.PAID, ((StockOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());

        orderService.markStockOrderReadyForDelivery(order.getId());
        assertEquals(StockOrderStatus.READY_FOR_DELIVERY, ((StockOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());

        orderService.completeStockOrder(order.getId());
        assertEquals(StockOrderStatus.COMPLETED, ((StockOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());
    }

    @Test
    void customOrderLifecycleShouldMoveThroughStatuses() {
        CustomOrder order = orderService.createCustomOrder(client, createConfiguration());

        orderService.payCustomOrder(order.getId());
        assertEquals(CustomOrderStatus.PAID, ((CustomOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());

        orderService.moveCustomOrderToAwaitingCarDelivery(order.getId());
        assertEquals(CustomOrderStatus.AWAITING_CAR_DELIVERY, ((CustomOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());

        orderService.markCustomOrderReadyForDelivery(order.getId());
        assertEquals(CustomOrderStatus.READY_FOR_DELIVERY, ((CustomOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());

        orderService.completeCustomOrder(order.getId());
        assertEquals(CustomOrderStatus.COMPLETED, ((CustomOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());
    }

    @Test
    void assignManagerShouldOverrideAssignedManager() {
        StockOrder order = orderService.createStockOrder(client, stockCar.getId());

        orderService.assignManager(order.getId(), borisManager);

        assertEquals("Boris Manager", orderRepository.findById(order.getId()).orElseThrow().getManager().getFullName());
    }

    @Test
    void assignManagerShouldThrowWhenOrderNotFound() {
        assertThrows(EntityNotFoundException.class, () -> orderService.assignManager(UUID.randomUUID(), alexManager));
    }

    @Test
    void getAllOrdersShouldReturnSavedOrders() {
        orderService.createStockOrder(client, stockCar.getId());

        Car availableCarForSecondOrder = new Car(
                UUID.randomUUID(),
                stockCar.getModel(),
                "Blue",
                true,
                false
        );
        carRepository.save(availableCarForSecondOrder);

        orderService.createStockOrder(client, availableCarForSecondOrder.getId());

        List<?> orders = orderService.getAllOrders();

        assertEquals(2, orders.size());
    }

    @Test
    void createStockOrderShouldThrowWhenNoManagersAvailable() {
        orderRepository = new InMemoryOrderRepository();
        carRepository = new InMemoryCarRepository();
        userRepository = new InMemoryUserRepository();
        orderService = new OrderService(orderRepository, carRepository, userRepository);

        Brand brand = new Brand(UUID.randomUUID(), "BMW");
        CarModel model = new CarModel(
                UUID.randomUUID(), brand, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));
        Car car = new Car(UUID.randomUUID(), model, "Black", true, true);
        carRepository.save(car);

        assertThrows(IllegalStateException.class, () -> orderService.createStockOrder(client, car.getId()));
    }

    @Test
    void payStockOrderShouldThrowWhenOrderIsCustomOrder() {
        CustomOrder customOrder = orderService.createCustomOrder(client, createConfiguration());

        assertThrows(IllegalStateException.class, () -> orderService.payStockOrder(customOrder.getId()));
    }

    @Test
    void payCustomOrderShouldThrowWhenOrderIsStockOrder() {
        StockOrder stockOrder = orderService.createStockOrder(client, stockCar.getId());

        assertThrows(IllegalStateException.class, () -> orderService.payCustomOrder(stockOrder.getId()));
    }

    @Test
    void cancelStockOrderShouldMoveOrderToCancelledStatus() {
        StockOrder order = orderService.createStockOrder(client, stockCar.getId());

        orderService.cancelStockOrder(order.getId());

        assertEquals(StockOrderStatus.CANCELLED,
                ((StockOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());
    }

    @Test
    void cancelCustomOrderShouldMoveOrderToCancelledStatus() {
        CustomOrder order = orderService.createCustomOrder(client, createConfiguration());

        orderService.cancelCustomOrder(order.getId());

        assertEquals(CustomOrderStatus.CANCELLED,
                ((CustomOrder) orderRepository.findById(order.getId()).orElseThrow()).getStatus());
    }

    private CarConfiguration createConfiguration() {
        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel carModel = new CarModel(
                UUID.randomUUID(),
                brand,
                "320i",
                "sedan",
                "petrol",
                184,
                2.0,
                "automatic",
                "rear",
                new BigDecimal("3000000")
        );

        ComponentOption option = new ComponentOption(
                ComponentType.WHEELS,
                "18 inch",
                new Money(new BigDecimal("100000")),
                Set.of(carModel.getId())
        );

        CarConfigurationModel model = new CarConfigurationModel(
                carModel,
                Set.of(ComponentType.WHEELS),
                Set.of(option)
        );

        CarConfiguration configuration = new CarConfiguration(model);
        configuration.selectOption(option);

        return configuration;
    }
}
