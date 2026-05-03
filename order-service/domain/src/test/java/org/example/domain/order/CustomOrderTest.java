package org.example.domain.order;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class CustomOrderTest {

    @Test
    void shouldMoveThroughValidLifecycle() {
        CustomOrder order = createCustomOrder();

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
        CustomOrder order = createCustomOrder();

        assertThatThrownBy(order::pay)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Custom order cannot be paid");
    }

    @Test
    void shouldNotAllowCancelCompletedOrder() {
        CustomOrder order = createCustomOrder();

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

    private CustomOrder createCustomOrder() {

        return new CustomOrder(
                UUID.randomUUID(),
                "user-1",
                UUID.randomUUID(),
                Set.of(UUID.randomUUID())
        );
    }
}
