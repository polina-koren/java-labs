package org.example.domain.order;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class StockOrderTest {

    @Test
    void shouldMoveThroughValidLifecycle() {
        StockOrder order = new StockOrder(
                UUID.randomUUID(),
                "user-1",
                UUID.randomUUID()
        );

        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.CREATED);

        order.assignManager("manager-1");
        assertThat(order.getManagerId()).isEqualTo("manager-1");
        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.APPROVED_BY_MANAGER);

        order.moveToAwaitingPayment();
        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.AWAITING_PAYMENT);

        order.pay();
        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.PAID);

        order.markReadyForDelivery();
        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.READY_FOR_DELIVERY);

        order.complete();
        assertThat(order.getStatus()).isEqualTo(StockOrderStatus.COMPLETED);
    }

    @Test
    void shouldNotAllowPaymentBeforeAwaitingPaymentStatus() {
        StockOrder order = new StockOrder(
                UUID.randomUUID(),
                "user-1",
                UUID.randomUUID()
        );

        assertThatThrownBy(order::pay)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Stock order cannot be paid");
    }

    @Test
    void shouldNotAllowCancelCompletedOrder() {
        StockOrder order = new StockOrder(
                UUID.randomUUID(),
                "user-1",
                UUID.randomUUID()
        );

        order.assignManager("manager-1");
        order.moveToAwaitingPayment();
        order.pay();
        order.markReadyForDelivery();
        order.complete();

        assertThatThrownBy(order::cancel)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Completed stock order cannot be cancelled");
    }
}
