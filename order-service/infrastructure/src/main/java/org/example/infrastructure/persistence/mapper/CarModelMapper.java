package org.example.infrastructure.persistence.mapper;

import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.springframework.stereotype.Component;

@Component
public class CarModelMapper {

    public CarModel toDomain(CarModelEntity entity) {

        Brand brand = new Brand(
                entity.getBrand().getId(),
                entity.getBrand().getName()
        );

        return new CarModel(
                entity.getId(),
                brand,
                entity.getName(),
                entity.getBodyType(),
                entity.getFuelType(),
                entity.getEnginePower(),
                entity.getEngineVolume(),
                entity.getTransmissionType(),
                entity.getDriveType(),
                entity.getBasePrice()
        );
    }
}
