package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Brand;
import org.example.domain.car.CarModel;
import org.example.domain.model.Money;
import org.example.domain.part.Part;
import org.example.infrastructure.persistence.entity.CarModelEntity;
import org.example.infrastructure.persistence.entity.PartEntity;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PartMapper {

    private final JpaCarModelRepository carModelRepository;

    public PartEntity toEntity(Part part) {

        PartEntity entity = new PartEntity();

        entity.setId(part.getId());
        entity.setName(part.getName());
        entity.setPrice(part.getPrice().getAmount());

        for (CarModel model : part.getCompatibleModels()) {
            CarModelEntity modelEntity = carModelRepository.findById(model.getId())
                    .orElseThrow(() -> new IllegalStateException("Car model not found: " + model.getId()));
            entity.getCompatibleModels().add(modelEntity);
        }

        return entity;
    }

    public Part toDomain(PartEntity entity) {
        Part part = new Part(
                entity.getId(),
                entity.getName(),
                new Money(entity.getPrice())
        );

        for (CarModelEntity modelEntity : entity.getCompatibleModels()) {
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

            part.addCompatibleModel(model);
        }

        return part;
    }

}
