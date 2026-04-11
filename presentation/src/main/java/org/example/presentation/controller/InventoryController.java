package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.InventoryService;
import org.example.domain.car.Car;
import org.example.domain.part.Part;
import org.example.presentation.dto.*;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory", description = "Управление складом: машины и запчасти")
public class InventoryController {

    private final InventoryService inventoryService;

    private final CarDtoMapper carMapper;

    @GetMapping("/cars")
    @Operation(summary = "Получить все машины")
    @ApiResponse(responseCode = "200", description = "Список машин")
    public List<CarResponseDto> getAllCars() {
        return inventoryService.getAllCars()
                .stream()
                .map(carMapper::toDto)
                .toList();
    }

    @GetMapping("/cars/{id}")
    @Operation(summary = "Получить машину по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Машина найдена"),
            @ApiResponse(responseCode = "404", description = "Машина не найдена")
    })
    public CarResponseDto getCar(@PathVariable UUID id) {
        return carMapper.toDto(inventoryService.getCarById(id));
    }

    @PostMapping("/cars")
    @Operation(summary = "Добавить машину на склад")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Машина добавлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public CarResponseDto addCar(@RequestBody InventoryCarCreateRequestDto dto) {

        Car car = new Car(
                UUID.randomUUID(),
                null,
                dto.getColor(),
                true,
                false
        );

        return carMapper.toDto(inventoryService.addCar(car));
    }

    @PutMapping("/cars")
    @Operation(summary = "Обновить машину")
    public CarResponseDto updateCar(@RequestBody Car car) {
        return carMapper.toDto(inventoryService.updateCar(car));
    }

    @GetMapping("/parts")
    @Operation(summary = "Получить все запчасти")
    @ApiResponse(responseCode = "200", description = "Список запчастей")
    public List<Part> getAllParts() {
        return inventoryService.getAllParts();
    }

    @GetMapping("/parts/{id}")
    @Operation(summary = "Получить запчасть по id")
    public Part getPart(@PathVariable UUID id) {
        return inventoryService.getPartById(id);
    }

    @PostMapping("/parts")
    @Operation(summary = "Добавить запчасть")
    public Part addPart(@RequestBody Part part) {
        return inventoryService.addPart(part);
    }

    @PutMapping("/parts")
    @Operation(summary = "Обновить запчасть")
    public Part updatePart(@RequestBody Part part) {
        return inventoryService.updatePart(part);
    }
}
