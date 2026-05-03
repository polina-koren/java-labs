package org.example.infrastructure.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.assembly.AssemblyOrder;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.exception.EntityNotFoundException;
import org.example.infrastructure.entity.AssemblyOrderEntity;
import org.example.infrastructure.entity.CarEntity;
import org.example.infrastructure.entity.CarModelEntity;
import org.example.infrastructure.entity.ComponentOptionEntity;
import org.example.infrastructure.repository.JpaCarModelRepository;
import org.example.infrastructure.repository.JpaCarRepository;
import org.example.infrastructure.repository.JpaComponentOptionRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AssemblyOrderMapper {

    private final JpaCarRepository carRepository;

    private final JpaCarModelRepository carModelRepository;

    private final JpaComponentOptionRepository componentOptionRepository;

    public AssemblyOrderEntity toEntity(AssemblyOrder assemblyOrder) {

        AssemblyOrderEntity entity = new AssemblyOrderEntity();

        entity.setId(assemblyOrder.getId());
        entity.setSourceOrderId(assemblyOrder.getSourceOrderId());
        entity.setCar(findCar(assemblyOrder.getCarId()));
        entity.setCarModel(findCarModel(assemblyOrder.getCarModelId()));
        entity.setRequiredComponentIds(findRequiredComponents(assemblyOrder.getRequiredComponentIds()));
        entity.setSourceOrderType(assemblyOrder.getSourceOrderType());
        entity.setWarehouseEmployeeId(assemblyOrder.getWarehouseEmployeeId());
        entity.setStatus(assemblyOrder.getStatus());
        entity.setCreatedAt(assemblyOrder.getCreatedAt());
        entity.setUpdatedAt(assemblyOrder.getUpdatedAt());

        return entity;
    }

    public AssemblyOrder toDomain(AssemblyOrderEntity entity) {

        UUID carId = entity.getCar() == null ? null : entity.getCar().getId();
        UUID carModelId = entity.getCarModel() == null ? null : entity.getCarModel().getId();

        Set<UUID> requiredComponentIds = entity.getRequiredComponentIds() == null ? Set.of()
                : entity.getRequiredComponentIds().stream()
                  .map(ComponentOptionEntity::getId)
                  .collect(Collectors.toSet());

        return new AssemblyOrder(
                entity.getId(),
                entity.getSourceOrderId(),
                entity.getSourceOrderType(),
                carId,
                carModelId,
                requiredComponentIds,
                entity.getWarehouseEmployeeId(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.isRemoved()
        );
    }

    public void updateEntity(
            AssemblyOrderEntity entity,
            UUID carId,
            UUID carModelId,
            Set<UUID> requiredComponentIds,
            String warehouseEmployeeId,
            AssemblyOrderStatus status
    ) {
        entity.setCar(findCar(carId));
        entity.setCarModel(findCarModel(carModelId));
        entity.setRequiredComponentIds(findRequiredComponents(requiredComponentIds));
        entity.setWarehouseEmployeeId(warehouseEmployeeId);

        if (status != null) {
            entity.setStatus(status);
        }
    }

    private CarEntity findCar(UUID carId) {

        if (carId == null) {
            return null;
        }

        return carRepository.findById(carId).orElseThrow(() -> new EntityNotFoundException("Car not found"));
    }

    private CarModelEntity findCarModel(UUID carModelId) {

        if (carModelId == null) {
            return null;
        }

        return carModelRepository.findById(carModelId).orElseThrow(() -> new EntityNotFoundException("Car model not found"));
    }


    private Set<ComponentOptionEntity> findRequiredComponents(Set<UUID> componentIds) {

        if (componentIds == null || componentIds.isEmpty()) {
            return new HashSet<>();
        }

        Set<ComponentOptionEntity> components = new HashSet<>(componentOptionRepository.findAllById(componentIds));

        if (components.size() != componentIds.size()) {
            throw new EntityNotFoundException("Some component options were not found");
        }

        return components;
    }
}
