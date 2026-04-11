package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class TestDriveRequestCreateDto {

    private UUID clientId;
    private UUID carId;
    private LocalDateTime requestedDataTime;
}