package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.contracts.car.CarFilter;
import org.example.application.service.CarService;
import org.example.presentation.dto.CarFilterRequestDto;
import org.example.presentation.dto.CarRequestDTO;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/cars")
@RequiredArgsConstructor
@Tag(name = "Cars", description = "Работа с автомобилями")
public class CarController {

    private final CarService carService;
    private final CarDtoMapper carDtoMapper;

    @PreAuthorize("isAuthenticated()")
    @GetMapping
    @Operation(summary = "Получить список автомобилей с фильтрацией")
    @ApiResponse(responseCode = "200", description = "Список автомобилей")
    public ResponseEntity<List<CarResponseDto>> getAllCars(@ModelAttribute CarFilterRequestDto filterDto) {

        return new ResponseEntity<>(carService.filterCars(carDtoMapper.toFilter(filterDto))
                .stream()
                .map(carDtoMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/{id}")
    @Operation(summary = "Получить автомобиль по id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Автомобиль найден"),
            @ApiResponse(responseCode = "404", description = "Автомобиль не найден")
    })
    public ResponseEntity<CarResponseDto> getById(@PathVariable UUID id) {

        return new ResponseEntity<>(carDtoMapper.toDto(carService.getCarById(id)), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping
    @Operation(summary = "Добавить автомобиль на склад")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Автомобиль успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка в данных")
    })
    public ResponseEntity<CarResponseDto> add(@RequestBody CarRequestDTO dto) {

        return new ResponseEntity<>(carDtoMapper.toDto(carService.add(dto.getCarModelId(), dto.getColor())), HttpStatus.CREATED);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/filter")
    @Operation(summary = "Фильтрация автомобилей", description = "Получение списка автомобилей с фильтрацией по бренду, модели, характеристикам двигателя, цене и комплектующим")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список автомобилей успешно получен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса")
    })
    public ResponseEntity<List<CarResponseDto>> filterCars(
            @Parameter(description = "Параметры фильтрации автомобилей")
            CarFilter filter) {

        return new ResponseEntity<>(carService.filterCars(filter)
                .stream()
                .map(carDtoMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/{carId}")
    @Operation(summary = "Добавить автомобиль в тест-драйв")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Автомобиль добавлен"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<Void> addCar(@PathVariable UUID carId) {

        carService.addCarToTestDriveList(carId);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @DeleteMapping("/{carId}")
    @Operation(summary = "Убрать автомобиль из тест-драйва")
    public ResponseEntity<Void> deleteCar(@PathVariable UUID carId) {

        carService.removeCarFromTestDriveList(carId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
