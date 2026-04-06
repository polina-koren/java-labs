package org.example.domain.part;

import org.example.domain.car.CarModel;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import lombok.Getter;
import org.example.domain.model.Money;

@Getter
public class Part {

    private final UUID id;

    private final String name;

    private Money price;

    private final Set<CarModel> compatibleModels = new HashSet<>();

    public Part(UUID id, String name, Money price) {

        if (id == null) {
            throw new IllegalArgumentException("Part id cannot be null");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Part name cannot be empty");
        }

        if (price == null) {
            throw new IllegalArgumentException("Invalid part price");
        }

        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Set<CarModel> getCompatibleModels() {
        return Set.copyOf(compatibleModels);
    }

    public void addCompatibleModel(CarModel model) {

        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        compatibleModels.add(model);
    }

    public void removeCompatibleModel(CarModel model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null");
        }

        compatibleModels.remove(model);
    }

    public void updatePrice(Money newPrice) {

        if (newPrice == null) {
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
