package org.example.domain.car;

import java.util.UUID;

public class Car {

    private final UUID id;

    private final CarModel model;

    private final String color;

    private boolean available;

    private boolean availableForTestDrive;

    public Car(
            UUID id,
            CarModel model,
            String color,
            boolean available,
            boolean availableForTestDrive
    ) {

        if (id == null) {
            throw new IllegalArgumentException("Car id cannot be null");
        }

        if (model == null) {
            throw new IllegalArgumentException("Car model cannot be null");
        }

        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("Color cannot be empty");
        }

        this.id = id;
        this.model = model;
        this.color = color;
        this.available = available;
        this.availableForTestDrive = availableForTestDrive;
    }

    public UUID getId() {
        return id;
    }

    public CarModel getModel() {
        return model;
    }

    public String getColor() {
        return color;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean isAvailableForTestDrive() {
        return availableForTestDrive;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setAvailableForTestDrive(boolean availableForTestDrive) {
        this.availableForTestDrive = availableForTestDrive;
    }
}
