package org.example.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class OrderCreateRequestDto {

    private String type;

    private UUID carId;

    private UUID configurationModelId;
}
