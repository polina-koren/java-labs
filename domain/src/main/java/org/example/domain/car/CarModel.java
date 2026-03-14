package org.example.domain.car;

import java.math.BigDecimal;
import java.util.UUID;

public class CarModel {

    private final UUID id;

    private final Brand brand;

    private final String name;

    private final String bodyType;

    private final String fuelType;

    private final int enginePower;

    private final double engineVolume;

    private final String transmissionType;

    private final String driveType;

    private final BigDecimal basePrice;

    public CarModel(
            UUID id,
            Brand brand,
            String name,
            String bodyType,
            String fuelType,
            int enginePower,
            double engineVolume,
            String transmissionType,
            String driveType,
            BigDecimal basePrice
    ) {

        if (id == null) {
            throw new IllegalArgumentException("Model id cannot be null");
        }

        if (brand == null) {
            throw new IllegalArgumentException("Brand cannot be null");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Model name cannot be empty");
        }

        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid base price");
        }

        this.id = id;
        this.brand = brand;
        this.name = name;
        this.bodyType = bodyType;
        this.fuelType = fuelType;
        this.enginePower = enginePower;
        this.engineVolume = engineVolume;
        this.transmissionType = transmissionType;
        this.driveType = driveType;
        this.basePrice = basePrice;
    }

    public UUID getId() {
        return id;
    }

    public Brand getBrand() {
        return brand;
    }

    public String getName() {
        return name;
    }

    public String getBodyType() {
        return bodyType;
    }

    public String getFuelType() {
        return fuelType;
    }

    public int getEnginePower() {
        return enginePower;
    }

    public double getEngineVolume() {
        return engineVolume;
    }

    public String getTransmissionType() {
        return transmissionType;
    }

    public String getDriveType() {
        return driveType;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        CarModel carModel = (CarModel) o;
        return id.equals(carModel.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
