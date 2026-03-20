package org.example.domain.part;

import org.example.domain.car.CarModel;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Part {

    private final UUID id;

    private final String name;

    private BigDecimal price;

    private final Set<CarModel> compatibleModels = new HashSet<>();

    public Part(UUID id, String name, BigDecimal price) {

        if (id == null) {
            throw new IllegalArgumentException("Part id cannot be null");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Part name cannot be empty");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid part price");
        }

        this.id = id;
        this.name = name;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Set<CarModel> getCompatibleModels() {
        return compatibleModels;
    }

    public void addCompatibleModel(CarModel model) {

        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        compatibleModels.add(model);
    }

    public void removeCompatibleModel(CarModel model) {
        compatibleModels.remove(model);
    }

    public void updatePrice(BigDecimal newPrice) {

        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Invalid price");
        }

        this.price = newPrice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Part part = (Part) o;
        return id.equals(part.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
