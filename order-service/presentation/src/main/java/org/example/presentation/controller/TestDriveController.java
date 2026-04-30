package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.TestDriveService;
import org.example.presentation.config.security.CurrentUserService;
import org.example.presentation.dto.TestDriveRequestCreateDto;
import org.example.presentation.dto.TestDriveRequestResponseDto;
import org.example.presentation.mapper.TestDriveRequestDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/test-drive")
@RequiredArgsConstructor
@Tag(name = "Test Drive", description = "Тест-драйв автомобилей")
public class TestDriveController {

    private final TestDriveService testDriveService;
    private final CurrentUserService currentUserService;
    private final TestDriveRequestDtoMapper testDriveRequestDtoMapper;

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/{carId}")
    @Operation(summary = "Добавить автомобиль в тест-драйв")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Автомобиль добавлен"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<Void> addCar(@PathVariable UUID carId) {

        testDriveService.addCarToTestDriveList(carId);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @DeleteMapping("/{carId}")
    @Operation(summary = "Убрать автомобиль из тест-драйва")
    public ResponseEntity<Void> deleteCar(@PathVariable UUID carId) {

        testDriveService.removeCarFromTestDriveList(carId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @GetMapping("/requests")
    @Operation(summary = "Получить все заявки автомобилей на тест-драйв")
    @ApiResponse(responseCode = "200", description = "Список заявок")
    public ResponseEntity<List<TestDriveRequestResponseDto>> getAllRequests() {

        return new ResponseEntity<>(testDriveService.getAllRequests()
                .stream()
                .map(testDriveRequestDtoMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/requests")
    @Operation(summary = "Создать заявку на тест-драйв")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заявка создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<TestDriveRequestResponseDto> createRequest(@RequestBody TestDriveRequestCreateDto dto) {
        String ownerId = currentUserService.getCurrentUserId();

        return new ResponseEntity<>(testDriveRequestDtoMapper.toDto(
                testDriveService.createRequest(
                        ownerId,
                        dto.getCarId(),
                        dto.getRequestedDataTime()
                )
        ), HttpStatus.OK);
    }
}
