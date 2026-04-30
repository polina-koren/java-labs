package org.example.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "car_models")
@Getter
@Setter
public class CarModelEntity extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "brand_id")
    private BrandEntity brand;

    @Column(nullable = false)
    private String bodyType;

    @Column(nullable = false)
    private String fuelType;

    @Column(nullable = false)
    private Integer enginePower;

    @Column(nullable = false)
    private Double engineVolume;

    @Column(nullable = false)
    private String transmissionType;

    @Column(nullable = false)
    private String driveType;

    @Column(nullable = false)
    private BigDecimal basePrice;
}