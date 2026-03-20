package org.example.contracts.dto;

import java.util.List;

public class CarModelDto {

    private final String name;
    private final long basePrice;
    private final List<ComponentOptionDto> options;

    public CarModelDto(String name, long basePrice, List<ComponentOptionDto> options) {
        this.name = name;
        this.basePrice = basePrice;
        this.options = options;
    }

    public String getName() {
        return name;
    }

    public long getBasePrice() {
        return basePrice;
    }

    public List<ComponentOptionDto> getOptions() {
        return options;
    }
}
