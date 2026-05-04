package org.example.presentation.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class CarRequestDTO {

    private UUID carModelId;
    private String color;
}
