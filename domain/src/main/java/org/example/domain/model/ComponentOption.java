package org.example.domain.model;

import org.example.domain.car.CarModel;
import org.example.domain.exception.DomainValidationException;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class ComponentOption {

    private final ComponentType type;
    private final String name;
    private final Money priceDelta;
    private final Set<UUID> compatibleModelIds;

    public ComponentOption(ComponentType type, String name, Money priceDelta, Set<UUID> compatibleModelIds) {
        if (type == null) {
            throw new DomainValidationException("Component type mustn't be null");
        }
        if (name == null || name.isBlank()) {
            throw new DomainValidationException("Component name mustn't be blank");
        }
        if (priceDelta == null) {
            throw new DomainValidationException("Price delta mustn't be null");
        }
        if (compatibleModelIds == null || compatibleModelIds.isEmpty()) {
            throw new DomainValidationException("Compatible model ids mustn't be empty");
        }

        this.type = type;
        this.name = name;
        this.priceDelta = priceDelta;
        this.compatibleModelIds = new HashSet<>(compatibleModelIds);
    }

    public ComponentType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Money getPriceDelta() {
        return priceDelta;
    }

    public Set<UUID> getCompatibleModelIds() {
        return Set.copyOf(compatibleModelIds);
    }

    public boolean isCompatibleWith(CarModel model) {
        return model != null && compatibleModelIds.contains(model.getId());
    }

    @Override
    public String toString() {
        return name + " (" + priceDelta + ")";
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof ComponentOption that)) {
            return false;
        }

        return type == that.type
                && Objects.equals(name, that.name)
                && Objects.equals(priceDelta, that.priceDelta)
                && Objects.equals(compatibleModelIds, that.compatibleModelIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(type, name, priceDelta, compatibleModelIds);
    }
}
