package org.example.presentation.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class InventoryCarCreateRequestDto {

    private UUID carModelId;
    private String color;
}
