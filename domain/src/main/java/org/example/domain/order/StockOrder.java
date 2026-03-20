package org.example.domain.order;

import org.example.domain.car.Car;
import org.example.domain.user.User;

import java.util.UUID;

public class StockOrder extends Order {

    private final Car car;
    private StockOrderStatus status;

    public StockOrder(UUID id, User client, Car car) {
        super(id, client);

        if (car == null) {
            throw new IllegalArgumentException("Car cannot be null");
        }

        this.car = car;
        this.status = StockOrderStatus.CREATED;
    }

    public Car getCar() {
        return car;
    }

    public StockOrderStatus getStatus() {
        return status;
    }

    @Override
    public void assignManager(User manager) {
        super.assignManager(manager);
        this.status = StockOrderStatus.APPROVED_BY_MANAGER;
    }

    public void moveToAwaitingPayment() {
        if (status != StockOrderStatus.APPROVED_BY_MANAGER) {
            throw new IllegalStateException("Stock order cannot move to awaiting payment");
        }
        status = StockOrderStatus.AWAITING_PAYMENT;
    }

    public void pay() {
        if (status != StockOrderStatus.AWAITING_PAYMENT) {
            throw new IllegalStateException("Stock order cannot be paid");
        }
        status = StockOrderStatus.PAID;
    }

    public void markReadyForDelivery() {
        if (status != StockOrderStatus.PAID) {
            throw new IllegalStateException("Stock order cannot be marked ready for delivery");
        }
        status = StockOrderStatus.READY_FOR_DELIVERY;
    }

    public void complete() {
        if (status != StockOrderStatus.READY_FOR_DELIVERY) {
            throw new IllegalStateException("Stock order cannot be completed");
        }
        status = StockOrderStatus.COMPLETED;
    }

    public void cancel() {
        if (status == StockOrderStatus.COMPLETED) {
            throw new IllegalStateException("Completed stock order cannot be cancelled");
        }
        status = StockOrderStatus.CANCELLED;
    }
}
