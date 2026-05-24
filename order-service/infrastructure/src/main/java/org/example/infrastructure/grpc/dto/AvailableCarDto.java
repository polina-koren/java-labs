package org.example.infrastructure.grpc.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AvailableCarDto(UUID id,
                              String brand,
                              String model,
                              Integer year,
                              String color,
                              BigDecimal price)
{
}
