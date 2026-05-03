package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.CarConfigurationService;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.model.CarConfiguration;
import org.example.domain.model.CarConfigurationModel;
import org.example.domain.model.ComponentOption;
import org.example.presentation.dto.CarConfigurationModelResponseDto;
import org.example.presentation.dto.ConfigurationPriceRequestDto;
import org.example.presentation.dto.ConfigurationPriceResponseDto;
import org.example.presentation.mapper.CarConfigurationDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/configurations")
@RequiredArgsConstructor
@Tag(name = "Configurations", description = "Работа с конфигурацией автомобиля")
public class CarConfigurationController {

    private final CarConfigurationService carConfigurationService;
    private final CarConfigurationDtoMapper carConfigurationDtoMapper;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/models")
    @Operation(summary = "Получить все базовые модели конфигураций")
    @ApiResponse(responseCode = "200", description = "Список моделей конфигураций")
    public ResponseEntity<List<CarConfigurationModelResponseDto>> getAllModels() {

        return new ResponseEntity<>(carConfigurationService.getAllModels().stream()
                .map(carConfigurationDtoMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/models/{name}")
    @Operation(summary = "Получить модель конфигурации по имени автомобиля")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Модель найдена"),
            @ApiResponse(responseCode = "404", description = "Модель не найдена")
    })
    public ResponseEntity<CarConfigurationModelResponseDto> getModel(@PathVariable String name) {
        return new ResponseEntity<>(carConfigurationDtoMapper.toDto(carConfigurationService.getModel(name)), HttpStatus.OK);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/calculate-price")
    @Operation(summary = "Посчитать стоимость конфигурации")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Стоимость успешно рассчитана"),
            @ApiResponse(responseCode = "400", description = "Ошибка в параметрах"),
            @ApiResponse(responseCode = "404", description = "Модель или опция не найдена")
    })
    public ResponseEntity<ConfigurationPriceResponseDto> calculateTotalPrice(@RequestBody ConfigurationPriceRequestDto request) {
        CarConfigurationModel model = carConfigurationService.getModel(request.getModelName());
        CarConfiguration configuration = carConfigurationService.createConfiguration(model);

        if (request.getSelectedOptionNames() != null) {
            for (String optionName : request.getSelectedOptionNames()) {
                ComponentOption option = model.getAvailableOptions().stream()
                        .filter(item -> item.getName().equalsIgnoreCase(optionName))
                        .findFirst()
                        .orElseThrow(() -> new EntityNotFoundException("Option not found: " + optionName));

                carConfigurationService.selectOptions(configuration, option);
            }
        }

        return new ResponseEntity<>(carConfigurationDtoMapper.toPriceDto(configuration), HttpStatus.OK);
    }
}
