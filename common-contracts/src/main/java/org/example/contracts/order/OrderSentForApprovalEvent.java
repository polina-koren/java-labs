package org.example.contracts.order;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderSentForApprovalEvent {

    private UUID eventId;

    private UUID orderId;

    private OrderType orderType;

    private UUID carId;

    private UUID configurationModelId;

    private Set<UUID> selectedOptionIds;

    private String traceId;
}
