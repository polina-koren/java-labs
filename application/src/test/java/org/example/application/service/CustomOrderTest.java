package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.model.*;
import org.example.domain.order.CustomOrder;
import org.example.domain.order.CustomOrderStatus;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class CustomOrderTest {

    private CustomOrder order;

    @BeforeEach
    void setUp() {
        User client = new User(UUID.randomUUID(), "Client Name", UserRole.CLIENT);

        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel carModel = new CarModel(
                UUID.randomUUID(),
                brand,
                "320i",
                "Sedan",
                "Petrol",
                184,
                2.0,
                "Automatic",
                "RWD",
                BigDecimal.valueOf(3_000_000)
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

        order = new CustomOrder(UUID.randomUUID(), client, configuration);
    }

    @Test
    void validLifecycleShouldCompleteOrder() {
        order.approveByWarehouse();
        order.moveToAwaitingPayment();
        order.pay();
        order.moveToAwaitingCarDelivery();
        order.markReadyForDelivery();
        order.complete();

        assertEquals(CustomOrderStatus.COMPLETED, order.getStatus());
    }

    @Test
    void payShouldThrowWhenStatusIsInvalid() {
        assertThrows(IllegalStateException.class, order::pay);
    }

    @Test
    void cancelShouldThrowWhenOrderAlreadyCompleted() {
        order.approveByWarehouse();
        order.moveToAwaitingPayment();
        order.pay();
        order.moveToAwaitingCarDelivery();
        order.markReadyForDelivery();
        order.complete();

        assertThrows(IllegalStateException.class, order::cancel);
    }
}