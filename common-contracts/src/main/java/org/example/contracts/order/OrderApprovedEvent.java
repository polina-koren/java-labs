package org.example.contracts.order;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OrderApprovedEvent {

    private UUID eventId;

    private UUID orderId;

    private UUID assemblyOrderId;

    private String traceId;
}
