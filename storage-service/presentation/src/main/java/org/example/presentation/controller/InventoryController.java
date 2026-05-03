package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.InventoryService;
import org.example.domain.car.Car;
import org.example.domain.part.Part;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.dto.InventoryCarCreateRequestDto;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    @PreAuthorize("hasAnyRole('MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN')")
    @GetMapping("/cars")
    @Operation(summary = "Получить все машины")
    @ApiResponse(responseCode = "200", description = "Список машин")
    public ResponseEntity<List<CarResponseDto>> getAllCars() {
        return new ResponseEntity<>(inventoryService.getAllCars()
                .stream()
                .map(carMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'WAREHOUSE_ADMIN', 'ADMIN')")
    @GetMapping("/cars/{id}")
    @Operation(summary = "Получить машину по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Машина найдена"),
            @ApiResponse(responseCode = "404", description = "Машина не найдена")
    })
    public ResponseEntity<CarResponseDto> getCar(@PathVariable UUID id) {
        return new ResponseEntity<>(carMapper.toDto(inventoryService.getCarById(id)), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/cars")
    @Operation(summary = "Добавить машину на склад")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Машина добавлена"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<CarResponseDto> addCar(@RequestBody InventoryCarCreateRequestDto dto) {

        Car car = new Car(
                UUID.randomUUID(),
                null,
                dto.getColor(),
                true,
                false
        );

        return new ResponseEntity<>(carMapper.toDto(inventoryService.addCar(car)), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PutMapping("/cars")
    @Operation(summary = "Обновить машину")
    public ResponseEntity<CarResponseDto> updateCar(@RequestBody Car car) {
        return new ResponseEntity<>(carMapper.toDto(inventoryService.updateCar(car)), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @GetMapping("/parts")
    @Operation(summary = "Получить все запчасти")
    @ApiResponse(responseCode = "200", description = "Список запчастей")
    public ResponseEntity<List<Part>> getAllParts() {

        return new ResponseEntity<>(inventoryService.getAllParts(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @GetMapping("/parts/{id}")
    @Operation(summary = "Получить запчасть по id")
    public ResponseEntity<Part> getPart(@PathVariable UUID id) {

        return new ResponseEntity<>(inventoryService.getPartById(id), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/parts")
    @Operation(summary = "Добавить запчасть")
    public ResponseEntity<Part> addPart(@RequestBody Part part) {

        return new ResponseEntity<>(inventoryService.addPart(part), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PutMapping("/parts")
    @Operation(summary = "Обновить запчасть")
    public ResponseEntity<Part> updatePart(@RequestBody Part part) {

        return new ResponseEntity<>(inventoryService.updatePart(part), HttpStatus.OK);
    }
}
