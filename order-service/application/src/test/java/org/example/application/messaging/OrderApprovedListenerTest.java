package org.example.application.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.application.service.OrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.contracts.order.OrderApprovedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderApprovedListenerTest {

    private final OrderService orderService = mock(OrderService.class);

    private final ProcessedMessageService processedMessageService = mock(ProcessedMessageService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final OrderApprovedListener listener =
            new OrderApprovedListener(orderService, processedMessageService, objectMapper);

    @Test
    void shouldApproveOrderAndMarkMessageProcessedWhenEventIsNew() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();
        UUID assemblyOrderId = UUID.randomUUID();

        OrderApprovedEvent event = new OrderApprovedEvent(
                eventId,
                orderId,
                assemblyOrderId,
                "trace-1"
        );

        when(processedMessageService.isProcessed(eventId)).thenReturn(false);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(orderService).approveAfterAssembly(orderId);
        verify(processedMessageService).markProcessed(eventId, "OrderApproved");
    }

    @Test
    void shouldSkipProcessingWhenEventAlreadyProcessed() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        OrderApprovedEvent event = new OrderApprovedEvent(
                eventId,
                orderId,
                UUID.randomUUID(),
                "trace-1"
        );

        when(processedMessageService.isProcessed(eventId)).thenReturn(true);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(orderService, never()).approveAfterAssembly(any());
        verify(processedMessageService, never()).markProcessed(any(), anyString());
    }
}
