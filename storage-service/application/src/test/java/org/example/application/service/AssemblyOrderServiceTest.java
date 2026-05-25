package org.example.application.service;

import org.example.contracts.order.OrderApprovedEvent;
import org.example.contracts.order.OrderRejectedEvent;
import org.example.domain.assembly.AssemblyOrder;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.assembly.SourceOrderType;
import org.example.domain.user.UserRole;
import org.example.infrastructure.entity.AssemblyOrderEntity;
import org.example.infrastructure.mapper.AssemblyOrderMapper;
import org.example.infrastructure.repository.JpaAssemblyOrderRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.*;

class AssemblyOrderServiceTest {

    private final JpaAssemblyOrderRepository assemblyOrderRepository =
            mock(JpaAssemblyOrderRepository.class);

    private final AssemblyOrderMapper assemblyOrderMapper =
            mock(AssemblyOrderMapper.class);

    private final AuthorizationService authorizationService =
            mock(AuthorizationService.class);

    private final OutboxService outboxService =
            mock(OutboxService.class);

    private final AssemblyOrderService service = new AssemblyOrderService(
            assemblyOrderRepository,
            assemblyOrderMapper,
            authorizationService,
            outboxService
    );

    @Test
    void updateShouldCreateOrderApprovedOutboxEventWhenStatusIsAssembled() {
        UUID assemblyOrderId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();

        AssemblyOrderEntity entity = new AssemblyOrderEntity();

        AssemblyOrder oldOrder = new AssemblyOrder(
                assemblyOrderId,
                sourceOrderId,
                SourceOrderType.STOCK,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.CREATED,
                null,
                null,
                false
        );

        AssemblyOrder savedOrder = new AssemblyOrder(
                assemblyOrderId,
                sourceOrderId,
                SourceOrderType.STOCK,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.ASSEMBLED,
                null,
                null,
                false
        );

        when(assemblyOrderRepository.findByIdAndRemovedFalse(assemblyOrderId))
                .thenReturn(Optional.of(entity));

        when(assemblyOrderMapper.toDomain(entity))
                .thenReturn(oldOrder, savedOrder);

        when(assemblyOrderMapper.toEntity(any(AssemblyOrder.class)))
                .thenReturn(entity);

        when(assemblyOrderRepository.save(entity))
                .thenReturn(entity);

        AssemblyOrder result = service.update(
                assemblyOrderId,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.ASSEMBLED
        );

        assertThat(result.getStatus()).isEqualTo(AssemblyOrderStatus.ASSEMBLED);

        verify(authorizationService).checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        ArgumentCaptor<Object> payloadCaptor =
                ArgumentCaptor.forClass(Object.class);

        verify(outboxService).saveEvent(
                eq(assemblyOrderId),
                eq("ASSEMBLY_ORDER"),
                eq("OrderApproved"),
                payloadCaptor.capture(),
                anyString()
        );

        assertThat(payloadCaptor.getValue()).isInstanceOf(OrderApprovedEvent.class);

        OrderApprovedEvent event = (OrderApprovedEvent) payloadCaptor.getValue();

        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getOrderId()).isEqualTo(sourceOrderId);
        assertThat(event.getAssemblyOrderId()).isEqualTo(assemblyOrderId);
        assertThat(event.getTraceId()).isNotBlank();
    }

    @Test
    void updateShouldCreateOrderRejectedOutboxEventWhenStatusIsFail() {
        UUID assemblyOrderId = UUID.randomUUID();
        UUID sourceOrderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();

        AssemblyOrderEntity entity = new AssemblyOrderEntity();

        AssemblyOrder oldOrder = new AssemblyOrder(
                assemblyOrderId,
                sourceOrderId,
                SourceOrderType.STOCK,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.CREATED,
                null,
                null,
                false
        );

        AssemblyOrder savedOrder = new AssemblyOrder(
                assemblyOrderId,
                sourceOrderId,
                SourceOrderType.STOCK,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.FAIL,
                null,
                null,
                false
        );

        when(assemblyOrderRepository.findByIdAndRemovedFalse(assemblyOrderId))
                .thenReturn(Optional.of(entity));

        when(assemblyOrderMapper.toDomain(entity))
                .thenReturn(oldOrder, savedOrder);

        when(assemblyOrderMapper.toEntity(any(AssemblyOrder.class)))
                .thenReturn(entity);

        when(assemblyOrderRepository.save(entity))
                .thenReturn(entity);

        AssemblyOrder result = service.update(
                assemblyOrderId,
                carId,
                null,
                Set.of(),
                null,
                AssemblyOrderStatus.FAIL
        );

        assertThat(result.getStatus()).isEqualTo(AssemblyOrderStatus.FAIL);

        verify(authorizationService).checkRole(UserRole.ADMIN, UserRole.WAREHOUSE_ADMIN);

        ArgumentCaptor<Object> payloadCaptor =
                ArgumentCaptor.forClass(Object.class);

        verify(outboxService).saveEvent(
                eq(assemblyOrderId),
                eq("ASSEMBLY_ORDER"),
                eq("OrderRejected"),
                payloadCaptor.capture(),
                anyString()
        );

        assertThat(payloadCaptor.getValue()).isInstanceOf(OrderRejectedEvent.class);

        OrderRejectedEvent event = (OrderRejectedEvent) payloadCaptor.getValue();

        assertThat(event.getEventId()).isNotNull();
        assertThat(event.getOrderId()).isEqualTo(sourceOrderId);
        assertThat(event.getAssemblyOrderId()).isEqualTo(assemblyOrderId);
        assertThat(event.getReason()).isEqualTo("Assembly failed");
        assertThat(event.getTraceId()).isNotBlank();
    }
}
