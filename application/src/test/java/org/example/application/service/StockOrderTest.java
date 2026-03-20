package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.order.StockOrder;
import org.example.domain.order.StockOrderStatus;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class StockOrderTest {
    private StockOrder order;
    private User manager;

    @BeforeEach
    void setUp() {
        User client = new User(UUID.randomUUID(), "Client Name", UserRole.CLIENT);
        manager = new User(UUID.randomUUID(), "Manager Name", UserRole.MANAGER);
        Brand brand = new Brand(UUID.randomUUID(), "BMW");
        CarModel model = new CarModel(
                UUID.randomUUID(), brand, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));
        Car car = new Car(UUID.randomUUID(), model, "Black", true, true);
        order = new StockOrder(UUID.randomUUID(), client, car);
    }

    @Test
    void assignManagerShouldMoveStatusToApproved() {
        order.assignManager(manager);

        assertEquals(StockOrderStatus.APPROVED_BY_MANAGER, order.getStatus());
        assertEquals(manager.getId(), order.getManager().getId());
    }

    @Test
    void validLifecycleShouldCompleteOrder() {
        order.assignManager(manager);
        order.moveToAwaitingPayment();
        order.pay();
        order.markReadyForDelivery();
        order.complete();

        assertEquals(StockOrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void payShouldThrowWhenStatusIsInvalid() {
        assertThrows(IllegalStateException.class, order::pay);
    }

    @Test
    void cancelShouldThrowWhenOrderAlreadyCompleted() {
        order.assignManager(manager);
        order.moveToAwaitingPayment();
        order.pay();
        order.markReadyForDelivery();
        order.complete();

        assertThrows(IllegalStateException.class, order::cancel);
    }
}
