package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.CarService;
import org.example.contracts.car.CarFilter;
import org.example.presentation.dto.CarFilterRequestDto;
import org.example.presentation.dto.CarRequestDTO;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.mapper.CarDtoMapper;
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

    @GetMapping
    @Operation(summary = "Получить список автомобилей с фильтрацией")
    @ApiResponse(responseCode = "200", description = "Список автомобилей")
    public List<CarResponseDto> getAllCars(@ModelAttribute CarFilterRequestDto filterDto) {

        return carService.filterCars(carDtoMapper.toFilter(filterDto))
                .stream()
                .map(carDtoMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить автомобиль по id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Автомобиль найден"),
            @ApiResponse(responseCode = "404", description = "Автомобиль не найден")
    })
    public CarResponseDto getById(@PathVariable UUID id) {

        return carDtoMapper.toDto(carService.getCarById(id));
    }

    @PostMapping
    @Operation(summary = "Добавить автомобиль на склад")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Автомобиль успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка в данных")
    })
    public CarResponseDto add(@RequestBody CarRequestDTO dto) {

        return carDtoMapper.toDto(carService.add(dto.getCarModelId(), dto.getColor()));
    }

    @GetMapping("/cars/filter")
    @Operation(summary = "Фильтрация автомобилей", description = "Получение списка автомобилей с фильтрацией по бренду, модели, характеристикам двигателя, цене и комплектующим")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список автомобилей успешно получен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса")
    })
    public List<CarResponseDto> filterCars(
            @Parameter(description = "Параметры фильтрации автомобилей")
            CarFilter filter) {

        return carService.filterCars(filter)
                .stream()
                .map(carDtoMapper::toDto)
                .toList();
    }
}
