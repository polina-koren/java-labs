package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.CarModel;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.domain.model.Money;
import org.example.infrastructure.persistence.entity.CarConfigurationModelEntity;
import org.example.infrastructure.persistence.entity.ComponentOptionEntity;
import org.example.infrastructure.persistence.repository.JpaCarModelRepository;
import org.example.infrastructure.persistence.repository.JpaComponentOptionRepository;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class CarConfigurationModelMapper {

    private final CarModelMapper carModelMapper;

    private final JpaCarModelRepository carModelRepository;

    private final JpaComponentOptionRepository componentOptionRepository;

    public CarConfigurationModel toDomain(CarConfigurationModelEntity entity) {
        CarModel carModel = carModelMapper.toDomain(entity.getCarModel());

        Set<ComponentOption> options = entity.getAvailableOptions().stream()
                .map(this::toComponentOption)
                .collect(Collectors.toSet());

        return new CarConfigurationModel(
                carModel,
                entity.getRequiredComponentTypes(),
                options
        );
    }

    public CarConfigurationModelEntity toEntity(CarConfigurationModel model) {
        CarConfigurationModelEntity entity = new CarConfigurationModelEntity();

        entity.setId(model.getCarModel().getId());

        entity.setCarModel(
                carModelRepository.findById(model.getCarModel().getId())
                        .orElseThrow(() -> new IllegalStateException(
                                "CarModel not found: " + model.getCarModel().getId()
                        ))
        );

        entity.setRequiredComponentTypes(model.getRequiredComponentTypes());

        Set<ComponentOptionEntity> options = model.getAvailableOptions().stream()
                .map(this::findComponentOptionEntity)
                .collect(Collectors.toSet());

        entity.setAvailableOptions(options);

        return entity;
    }

    private ComponentOption toComponentOption(ComponentOptionEntity entity) {
        Set<UUID> compatibleModelIds = entity.getCompatibleModels().stream()
                .map(carModelEntity -> carModelEntity.getId())
                .collect(Collectors.toSet());

        return new ComponentOption(
                entity.getType(),
                entity.getName(),
                new Money(entity.getPriceDelta()),
                compatibleModelIds
        );
    }

    private ComponentOptionEntity findComponentOptionEntity(ComponentOption option) {
        return componentOptionRepository.findAll().stream()
                .filter(entity ->
                        entity.getType() == option.getType()
                                && entity.getName().equals(option.getName())
                                && entity.getPriceDelta().compareTo(option.getPriceDelta().getAmount()) == 0
                )
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Component option not found: " + option.getName()
                ));
    }
}
