package org.example.application.messaging;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.application.service.OrderService;
import org.example.application.service.ProcessedMessageService;
import org.example.contracts.messaging.RabbitMqNames;
import org.example.contracts.order.OrderApprovedEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderApprovedListener {

    private final OrderService orderService;

    private final ProcessedMessageService processedMessageService;

    private final ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMqNames.ORDER_ORDER_APPROVED_QUEUE)
    @Transactional
    public void handle(String payload) throws JsonProcessingException {
        log.info("Received OrderApproved payload: {}", payload);

        OrderApprovedEvent event =
                objectMapper.readValue(payload, OrderApprovedEvent.class);

        if (processedMessageService.isProcessed(event.getEventId())) {
            log.info(
                    "OrderApproved already processed: eventId={}, orderId={}",
                    event.getEventId(),
                    event.getOrderId()
            );
            return;
        }

        orderService.approveAfterAssembly(event.getOrderId());

        processedMessageService.markProcessed(
                event.getEventId(),
                "OrderApproved"
        );

        log.info("Order {} marked as READY_FOR_DELIVERY", event.getOrderId());
    }
}
