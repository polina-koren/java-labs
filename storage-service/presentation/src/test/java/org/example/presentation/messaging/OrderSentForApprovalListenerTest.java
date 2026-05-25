package org.example.presentation.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.application.service.AssemblyOrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.contracts.order.OrderSentForApprovalEvent;
import org.example.contracts.order.OrderType;
import org.example.domain.assembly.AssemblyOrder;
import org.example.domain.assembly.AssemblyOrderStatus;
import org.example.domain.assembly.SourceOrderType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderSentForApprovalListenerTest {

    private final AssemblyOrderService assemblyOrderService = mock(AssemblyOrderService.class);

    private final ProcessedMessageService processedMessageService = mock(ProcessedMessageService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final OrderSentForApprovalListener listener =
            new OrderSentForApprovalListener(assemblyOrderService, processedMessageService, objectMapper);

    @Test
    void shouldCreateAssemblyOrderAndMarkMessageProcessedWhenEventIsNew() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID carId = UUID.randomUUID();

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                eventId,
                orderId,
                OrderType.STOCK,
                carId,
                null,
                Set.of(),
                "trace-1"
        );

        AssemblyOrder assemblyOrder = new AssemblyOrder(
                UUID.randomUUID(),
                orderId,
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

        when(processedMessageService.isProcessed(eventId)).thenReturn(false);
        when(assemblyOrderService.createFromOrderSentForApprovalEvent(any(OrderSentForApprovalEvent.class)))
                .thenReturn(assemblyOrder);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(assemblyOrderService).createFromOrderSentForApprovalEvent(any(OrderSentForApprovalEvent.class));
        verify(processedMessageService).markProcessed(eventId, "OrderSentForApproval");
    }

    @Test
    void shouldSkipProcessingWhenEventAlreadyProcessed() throws Exception {
        UUID eventId = UUID.randomUUID();

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                eventId,
                UUID.randomUUID(),
                OrderType.STOCK,
                UUID.randomUUID(),
                null,
                Set.of(),
                "trace-1"
        );

        when(processedMessageService.isProcessed(eventId)).thenReturn(true);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(assemblyOrderService, never()).createFromOrderSentForApprovalEvent(any());
        verify(processedMessageService, never()).markProcessed(any(), anyString());
    }
}
