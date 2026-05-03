package org.example.presentation.messaging;

import lombok.RequiredArgsConstructor;
import org.example.application.service.AssemblyOrderService;
import org.example.contracts.messaging.RabbitMqNames;
import org.example.contracts.order.OrderSentForApprovalEvent;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderSentForApprovalListener {

    private final AssemblyOrderService assemblyOrderService;

    @RabbitListener(queues = RabbitMqNames.STORAGE_ORDER_SENT_FOR_APPROVAL_QUEUE)
    public void handle(OrderSentForApprovalEvent event) {
        assemblyOrderService.createFromOrderSentForApprovalEvent(event);
    }
}
