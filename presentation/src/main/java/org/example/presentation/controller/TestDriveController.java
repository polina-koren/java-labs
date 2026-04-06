package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.TestDriveService;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.presentation.dto.TestDriveRequestCreateDto;
import org.example.presentation.dto.TestDriveRequestResponseDto;
import org.example.presentation.mapper.TestDriveRequestDtoMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/test-drive")
@RequiredArgsConstructor
@Tag(name = "Test Drive", description = "Тест-драйв автомобилей")
public class TestDriveController {

    private final TestDriveService testDriveService;
    private final TestDriveRequestDtoMapper testDriveRequestDtoMapper;

    @PostMapping("/{carId}")
    @Operation(summary = "Добавить автомобиль в тест-драйв")
    public void addCar(@PathVariable UUID carId) {

        testDriveService.addCarToTestDriveList(carId);
    }

    @DeleteMapping("/{carId}")
    @Operation(summary = "Убрать автомобиль из тест-драйва")
    public void deleteCar(@PathVariable UUID carId) {

        testDriveService.removeCarFromTestDriveList(carId);
    }

    @GetMapping("/requests")
    @Operation(summary = "Получить все заявки автомобилей на тест-драйв")
    @ApiResponse(responseCode = "200", description = "Список заявок")
    public List<TestDriveRequestResponseDto> getAllRequests() {

        return testDriveService.getAllRequests()
                .stream()
                .map(testDriveRequestDtoMapper::toDto)
                .toList();
    }

    @PostMapping("/requests")
    @Operation(summary = "Создать заявку на тест-драйв")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заявка создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public TestDriveRequestResponseDto createRequest(@RequestBody TestDriveRequestCreateDto dto) {

        User client = new User(
                dto.getClientId(),
                "test-user",
                UserRole.CLIENT
        );

        return testDriveRequestDtoMapper.toDto(
                testDriveService.createRequest(
                        client,
                        dto.getCarId(),
                        dto.getRequestedDataTime()
                )
        );
    }
}
