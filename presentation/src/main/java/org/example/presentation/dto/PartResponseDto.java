package org.example.presentation.dto;

import lombok.Data;

import java.util.UUID;

@Data
public class PartResponseDto {

    private UUID id;
    private String name;
}
