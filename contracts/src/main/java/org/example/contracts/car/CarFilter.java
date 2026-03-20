package org.example.contracts.car;

import java.math.BigDecimal;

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

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getBodyType() {
        return bodyType;
    }

    public void setBodyType(String bodyType) {
        this.bodyType = bodyType;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public String getTransmissionType() {
        return transmissionType;
    }

    public void setTransmissionType(String transmissionType) {
        this.transmissionType = transmissionType;
    }

    public String getDriveType() {
        return driveType;
    }

    public void setDriveType(String driveType) {
        this.driveType = driveType;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getMinPower() {
        return minPower;
    }

    public void setMinPower(Integer minPower) {
        this.minPower = minPower;
    }

    public Integer getMaxPower() {
        return maxPower;
    }

    public void setMaxPower(Integer maxPower) {
        this.maxPower = maxPower;
    }

    public Double getMinEngineVolume() {
        return minEngineVolume;
    }

    public void setMinEngineVolume(Double minEngineVolume) {
        this.minEngineVolume = minEngineVolume;
    }

    public Double getMaxEngineVolume() {
        return maxEngineVolume;
    }

    public void setMaxEngineVolume(Double maxEngineVolume) {
        this.maxEngineVolume = maxEngineVolume;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }
}
