package org.example.domain.car;

import java.util.UUID;

public class Brand {

    private final UUID id;
    private final String name;

    public Brand(UUID id, String name) {

        if (id == null) {
            throw new IllegalArgumentException("Brand id cannot be null");
        }

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Brand name cannot be empty");
        }

        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Brand brand = (Brand) o;
        return id.equals(brand.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
