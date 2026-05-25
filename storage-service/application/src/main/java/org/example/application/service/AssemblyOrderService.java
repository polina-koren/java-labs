package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.contracts.order.OrderApprovedEvent;
import org.example.contracts.order.OrderRejectedEvent;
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

    private final OutboxService outboxService;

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

        AssemblyOrder oldOrder = assemblyOrderMapper.toDomain(entity);

        AssemblyOrder updatedOrder = new AssemblyOrder(
                oldOrder.getId(),
                oldOrder.getSourceOrderId(),
                oldOrder.getSourceOrderType(),

                carId != null ? carId : oldOrder.getCarId(),
                carModelId != null ? carModelId : oldOrder.getCarModelId(),
                requiredComponentIds != null ? requiredComponentIds : oldOrder.getRequiredComponentIds(),
                warehouseEmployeeId != null ? warehouseEmployeeId : oldOrder.getWarehouseEmployeeId(),
                status != null ? status : oldOrder.getStatus(),

                oldOrder.getCreatedAt(),
                null,
                oldOrder.isRemoved()
        );

        AssemblyOrderEntity savedEntity =
                assemblyOrderRepository.save(assemblyOrderMapper.toEntity(updatedOrder));

        AssemblyOrder savedOrder = assemblyOrderMapper.toDomain(savedEntity);

        publishResultEventIfNeeded(savedOrder);

        return savedOrder;
    }

    @Transactional
    public void delete(UUID id) {
        authorizationService.checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        AssemblyOrderEntity entity = assemblyOrderRepository.findByIdAndRemovedFalse(id)
                .orElseThrow(() -> new EntityNotFoundException("Assembly order not found"));

        entity.setRemoved(true);
        assemblyOrderRepository.save(entity);
    }

    @Transactional
    public AssemblyOrder createFromOrderSentForApprovalEvent(OrderSentForApprovalEvent event) {

        SourceOrderType sourceOrderType = toSourceOrderType(event.getOrderType());

        AssemblyOrder order = new AssemblyOrder(
                UUID.randomUUID(),
                event.getOrderId(),
                sourceOrderType,
                event.getCarId(),
                event.getConfigurationModelId(),
                event.getSelectedOptionIds(),
                null,
                AssemblyOrderStatus.CREATED,
                null,
                null,
                false
        );

        AssemblyOrderEntity saved =
                assemblyOrderRepository.save(assemblyOrderMapper.toEntity(order));

        return assemblyOrderMapper.toDomain(saved);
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

    private void publishResultEventIfNeeded(AssemblyOrder order) {
        String traceId = UUID.randomUUID().toString();

        if (order.getStatus() == AssemblyOrderStatus.ASSEMBLED) {
            OrderApprovedEvent event = new OrderApprovedEvent(
                    UUID.randomUUID(),
                    order.getSourceOrderId(),
                    order.getId(),
                    traceId
            );

            outboxService.saveEvent(
                    order.getId(),
                    "ASSEMBLY_ORDER",
                    "OrderApproved",
                    event,
                    traceId
            );
        }

        if (order.getStatus() == AssemblyOrderStatus.FAIL) {
            OrderRejectedEvent event = new OrderRejectedEvent(
                    UUID.randomUUID(),
                    order.getSourceOrderId(),
                    order.getId(),
                    "Assembly failed",
                    traceId
            );

            outboxService.saveEvent(
                    order.getId(),
                    "ASSEMBLY_ORDER",
                    "OrderRejected",
                    event,
                    traceId
            );
        }
    }
}