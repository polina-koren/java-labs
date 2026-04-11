package org.example.domain.car;

import java.util.UUID;
import lombok.Getter;

@Getter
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

    public void makeAvailable() {
        this.available = true;
    }

    public void makeUnavailable() {
        this.available = false;
    }

    public void enableTestDrive() {
        this.availableForTestDrive = true;
    }

    public void disableTestDrive() {
        this.availableForTestDrive = false;
    }
}
