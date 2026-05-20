package org.example.presentation.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.AssemblyOrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.contracts.messaging.RabbitMqNames;
import org.example.contracts.order.OrderSentForApprovalEvent;
import org.example.domain.assembly.AssemblyOrder;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderSentForApprovalListener {

    private final AssemblyOrderService assemblyOrderService;

    private final ProcessedMessageService processedMessageService;

    private final ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMqNames.STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE)
    public void handle(String payload) throws JsonProcessingException {
        log.info("Received raw OrderSentForApprovalEvent payload: {}", payload);

        OrderSentForApprovalEvent event =
                objectMapper.readValue(payload, OrderSentForApprovalEvent.class);

        if (processedMessageService.isProcessed(event.getEventId())) {
            log.info(
                    "OrderSentForApproval already processed: eventId={}, orderId={}",
                    event.getEventId(),
                    event.getOrderId()
            );
            return;
        }

        AssemblyOrder assemblyOrder =
                assemblyOrderService.createFromOrderSentForApprovalEvent(event);

        processedMessageService.markProcessed(
                event.getEventId(),
                "OrderSentForApproval"
        );

        log.info(
                "Created assembly order: id={}, sourceOrderId={}, status={}",
                assemblyOrder.getId(),
                assemblyOrder.getSourceOrderId(),
                assemblyOrder.getStatus()
        );
    }
}
