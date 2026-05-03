package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.StorageAdministrationService;
import org.example.domain.part.Part;
import org.example.domain.car.Car;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/system-administrator")
@RequiredArgsConstructor
@Tag(name = "System Administrator", description = "Администрирование системы")
public class StorageAdministrationController {

    private final StorageAdministrationService adminService;

    private final CarDtoMapper carMapper;

    @GetMapping("/cars")
    @Operation(summary = "Получить все машины")
    public ResponseEntity<List<CarResponseDto>> getAllCars() {

        return new ResponseEntity<>(adminService.getAllCars()
                .stream()
                .map(carMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PostMapping("/cars")
    @Operation(summary = "Добавить машину")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Машина добавлена"),
            @ApiResponse(responseCode = "400", description = "Недоступная операция")
    })
    public ResponseEntity<Car> saveCar(@RequestBody Car car) {

        return new ResponseEntity<>(adminService.saveCar(car), HttpStatus.CREATED);
    }

    @DeleteMapping("/cars/{id}")
    @Operation(summary = "Удалить машину")
    public ResponseEntity<Void> deleteCar(@PathVariable UUID id) {

        adminService.deleteCar(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/parts")
    @Operation(summary = "Получить все запчасти")
    public ResponseEntity<List<?>> getAllParts() {

        return new ResponseEntity<>(adminService.getAllParts(), HttpStatus.OK);
    }

    @PostMapping("/parts")
    @Operation(summary = "Добавить запчасть")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Запчасть добавлена"),
            @ApiResponse(responseCode = "400", description = "Операция недоступна")
    })
    public ResponseEntity<Void> savePart(@RequestBody Object part) {

        adminService.savePart((Part) part);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/parts/{id}")
    @Operation(summary = "Удалить запчасть")
    public ResponseEntity<Void> deletePart(@PathVariable UUID id) {

        adminService.deletePart(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
