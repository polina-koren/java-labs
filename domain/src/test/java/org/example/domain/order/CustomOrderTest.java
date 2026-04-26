package org.example.domain.order;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.model.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class CustomOrderTest {

    @Test
    void shouldMoveThroughValidLifecycle() {
        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                "user-1",
                createConfiguration()
        );

        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.CREATED);

        order.approveByWarehouse();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.APPROVED_BY_WAREHOUSE);

        order.moveToAwaitingPayment();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.AWAITING_PAYMENT);

        order.pay();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.PAID);

        order.moveToAwaitingCarDelivery();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.AWAITING_CAR_DELIVERY);

        order.markReadyForDelivery();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.READY_FOR_DELIVERY);

        order.complete();
        assertThat(order.getStatus()).isEqualTo(CustomOrderStatus.COMPLETED);
    }

    @Test
    void shouldNotAllowPaymentBeforeAwaitingPaymentStatus() {
        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                "user-1",
                createConfiguration()
        );

        assertThatThrownBy(order::pay)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Custom order cannot be paid");
    }

    @Test
    void shouldNotAllowCancelCompletedOrder() {
        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                "user-1",
                createConfiguration()
        );

        order.approveByWarehouse();
        order.moveToAwaitingPayment();
        order.pay();
        order.moveToAwaitingCarDelivery();
        order.markReadyForDelivery();
        order.complete();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Completed custom order cannot be cancelled");
    }

    private CarConfiguration createConfiguration() {
        Brand brand = new Brand(UUID.randomUUID(), "BMW");

        CarModel carModel = new CarModel(
                UUID.randomUUID(),
                brand,
                "M5",
                "Sedan",
                "Gasoline",
                600,
                4.4,
                "Automatic",
                "AWD",
                BigDecimal.valueOf(10_000_000)
        );

        ComponentOption colorOption = new ComponentOption(
                ComponentType.COLOR,
                "Black",
                Money.of(0),
                Set.of(carModel.getId())
        );

        CarConfigurationModel configurationModel = new CarConfigurationModel(
                carModel,
                Set.of(),
                Set.of(colorOption)
        );

        CarConfiguration configuration = new CarConfiguration(configurationModel);
        configuration.selectOption(colorOption);

        return configuration;
    }
}
