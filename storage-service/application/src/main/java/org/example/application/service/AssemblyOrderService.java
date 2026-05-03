package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.contracts.order.OrderSentForApprovalEvent;
import org.example.contracts.order.OrderType;
import org.example.domain.assembly.AssemblyOrder;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.assembly.SourceOrderType;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.user.UserRole;
import org.example.infrastructure.entity.AssemblyOrderEntity;
import org.example.infrastructure.mapper.AssemblyOrderMapper;
import org.example.infrastructure.repository.JpaAssemblyOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AssemblyOrderService {

    private final JpaAssemblyOrderRepository assemblyOrderRepository;

    private final AssemblyOrderMapper assemblyOrderMapper;

    private final AuthorizationService authorizationService;

    @Transactional
    public AssemblyOrder create(
            UUID sourceOrderId,
            SourceOrderType sourceOrderType,
            UUID carId,
            UUID carModelId,
            Set<UUID> requiredComponentIds,
            String warehouseEmployeeId
    ) {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        AssemblyOrder order = new AssemblyOrder(
                UUID.randomUUID(),
                sourceOrderId,
                sourceOrderType,
                carId,
                carModelId,
                requiredComponentIds,
                warehouseEmployeeId,
                AssemblyOrderStatus.CREATED,
                null,
                null,
                false
        );

        AssemblyOrderEntity saved = assemblyOrderRepository.save(assemblyOrderMapper.toEntity(order));

        return assemblyOrderMapper.toDomain(saved);
    }

    @Transactional(readOnly = true)
    public List<AssemblyOrder> getAll() {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        return assemblyOrderRepository.findAllByRemovedFalse()
                .stream()
                .map(assemblyOrderMapper::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssemblyOrder getById(UUID id) {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        return assemblyOrderRepository.findByIdAndRemovedFalse(id)
                .map(assemblyOrderMapper::toDomain)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order not found"));
    }

    @Transactional
    public AssemblyOrder update(
            UUID id,
            UUID carId,
            UUID carModelId,
            Set<UUID> requiredComponentIds,
            String warehouseEmployeeId,
            AssemblyOrderStatus status
    ) {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        AssemblyOrderEntity entity = assemblyOrderRepository.findByIdAndRemovedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order not found"));

        assemblyOrderMapper.updateEntity(
                entity,
                carId,
                carModelId,
                requiredComponentIds,
                warehouseEmployeeId,
                status
        );

        AssemblyOrderEntity saved = assemblyOrderRepository.save(entity);

        return assemblyOrderMapper.toDomain(saved);
    }

    @Transactional
    public void delete(UUID id) {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        AssemblyOrderEntity entity = assemblyOrderRepository.findByIdAndRemovedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order not found"));

        entity.setRemoved(true);
        assemblyOrderRepository.save(entity);
    }

    public AssemblyOrder createFromOrderSentForApprovalEvent(OrderSentForApprovalEvent event) {
        return create(
                event.getOrderId(),
                toSourceOrderType(event.getOrderType()),
                event.getCarId(),
                event.getConfigurationModelId(),
                event.getSelectedOptionIds(),
                null
        );
    }

    private SourceOrderType toSourceOrderType(OrderType orderType) {
        if (orderType == null) {
            throw new IllegalArgumentException("Order type cannot be null");
        }

        return switch (orderType) {
            case STOCK -> SourceOrderType.STOCK;
            case CUSTOM -> SourceOrderType.CUSTOM;
        };
    }
}