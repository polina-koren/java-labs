package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class TestDriveRequestResponseDto {

    private UUID id;
    private String ownerId;
    private  UUID carId;
    private LocalDateTime requestedDateTime;
}
