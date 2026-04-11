package org.example.contracts.car;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Data;
import lombok.Getter;

@Data
public class CarFilter {

    private String brand;
    private String model;
    private String bodyType;
    private String fuelType;
    private String transmissionType;
    private String driveType;
    private String color;

    private Integer minPower;
    private Integer maxPower;

    private Double minEngineVolume;
    private Double maxEngineVolume;

    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    private UUID partId;
}
