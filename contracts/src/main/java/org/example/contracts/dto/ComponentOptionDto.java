package org.example.contracts.dto;

public class ComponentOptionDto {

    private final String type;
    private final String name;
    private final long price;

    public ComponentOptionDto(String type, String name, long price) {
        this.type = type;
        this.name = name;
        this.price = price;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public long getPrice() {
        return price;
    }
}
