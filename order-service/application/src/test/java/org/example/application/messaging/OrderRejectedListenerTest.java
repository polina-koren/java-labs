package org.example.application.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.application.service.OrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.contracts.order.OrderRejectedEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRejectedListenerTest {

    private final OrderService orderService = mock(OrderService.class);

    private final ProcessedMessageService processedMessageService = mock(ProcessedMessageService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final OrderRejectedListener listener =
            new OrderRejectedListener(orderService, processedMessageService, objectMapper);

    @Test
    void shouldRejectOrderAndMarkMessageProcessedWhenEventIsNew() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        OrderRejectedEvent event = new OrderRejectedEvent(
                eventId,
                orderId,
                UUID.randomUUID(),
                "Assembly failed",
                "trace-1"
        );

        when(processedMessageService.isProcessed(eventId)).thenReturn(false);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(orderService).rejectAfterAssembly(orderId);
        verify(processedMessageService).markProcessed(eventId, "OrderRejected");
    }

    @Test
    void shouldSkipProcessingWhenEventAlreadyProcessed() throws Exception {
        UUID eventId = UUID.randomUUID();

        OrderRejectedEvent event = new OrderRejectedEvent(
                eventId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Assembly failed",
                "trace-1"
        );

        when(processedMessageService.isProcessed(eventId)).thenReturn(true);

        listener.handle(objectMapper.writeValueAsString(event));

        verify(orderService, never()).rejectAfterAssembly(any());
        verify(processedMessageService, never()).markProcessed(any(), anyString());
    }
}
