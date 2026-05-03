package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarResponseDto {

    private UUID id;

    private String brand;
    private String model;

    private String color;

    private boolean available;
    private boolean availableForTestDrive;
}
