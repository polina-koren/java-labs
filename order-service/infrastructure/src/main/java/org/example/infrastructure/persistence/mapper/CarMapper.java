package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CarMapper {

    private final JpaCarModelRepository carModelRepository;

    public CarEntity toEntity(Car car) {

        CarEntity entity = new CarEntity();

        entity.setId(car.getId());
        entity.setColor(car.getColor());
        entity.setAvailable(car.isAvailable());
        entity.setAvailableForTestDrive(car.isAvailableForTestDrive());

        CarModelEntity modelEntity = carModelRepository
                .findById(car.getModel().getId())
                .orElseThrow(() -> new RuntimeException("Car model not found"));

        entity.setModel(modelEntity);

        return entity;
    }

    public Car toDomain(CarEntity entity) {

        CarModelEntity modelEntity = entity.getModel();

        Brand brand = new Brand(
                modelEntity.getBrand().getId(),
                modelEntity.getBrand().getName()
        );

        CarModel model = new CarModel(
                modelEntity.getId(),
                brand,
                modelEntity.getName(),
                modelEntity.getBodyType(),
                modelEntity.getFuelType(),
                modelEntity.getEnginePower(),
                modelEntity.getEngineVolume(),
                modelEntity.getTransmissionType(),
                modelEntity.getDriveType(),
                modelEntity.getBasePrice()
        );

        return new Car(
                entity.getId(),
                model,
                entity.getColor(),
                entity.isAvailable(),
                entity.isAvailableForTestDrive()
        );
    }
}
