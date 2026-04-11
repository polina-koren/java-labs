package org.example.presentation.dto;

import lombok.Data;

@Data
public class CarFilterRequestDto {

    private String brand;
    private String model;
    private String color;
    private String bodyType;
    private String fuelType;
    private String transmissionType;
    private String driveType;

    private Integer minPower;
    private Integer maxPower;

    private Double minEngineVolume;
    private Double maxEngineVolume;

    private Double minPrice;
    private Double maxPrice;
}
