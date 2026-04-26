package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class OrderResponseDto {

    private UUID id;
    private String type;

    private String ownerId;
    private String managerId;

    private UUID carId;
    private String configurationName;

    private String status;

    private LocalDateTime createdAt;
}
