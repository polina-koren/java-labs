package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.SystemAdministratorService;
import org.example.domain.car.Car;
import org.example.domain.order.Order;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/system-administrator")
@RequiredArgsConstructor
@Tag(name = "System Administrator", description = "Администрирование системы")
public class SystemAdministratorController {

    private final SystemAdministratorService adminService;

    private final CarDtoMapper carMapper;

    @GetMapping("/users")
    @Operation(summary = "Получить всех пользователей")
    @ApiResponse(responseCode = "200", description = "Список пользователей")
    public List<?> getAllUsers() {

        return adminService.getAllUsers();
    }

    @PostMapping("/users")
    @Operation(summary = "Создать пользователя")
    public void saveUser(@RequestBody Object user) {

        adminService.saveUser((org.example.domain.user.User) user);
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Удалить пользователя")
    public void deleteUser(@PathVariable UUID id) {

        adminService.deleteUser(id);
    }

    @GetMapping("/cars")
    @Operation(summary = "Получить все машины")
    public List<CarResponseDto> getAllCars() {

        return adminService.getAllCars()
                .stream()
                .map(carMapper::toDto)
                .toList();
    }

    @PostMapping("/cars")
    @Operation(summary = "Добавить машину")
    public Car saveCar(@RequestBody Car car) {
        return adminService.saveCar(car);
    }

    @DeleteMapping("/cars/{id}")
    @Operation(summary = "Удалить машину")
    public void deleteCar(@PathVariable UUID id) {

        adminService.deleteCar(id);
    }

    @GetMapping("/parts")
    @Operation(summary = "Получить все запчасти")
    public List<?> getAllParts() {

        return adminService.getAllParts();
    }

    @PostMapping("/parts")
    @Operation(summary = "Добавить запчасть")
    public void savePart(@RequestBody Object part) {

        adminService.savePart((org.example.domain.part.Part) part);
    }

    @DeleteMapping("/parts/{id}")
    @Operation(summary = "Удалить запчасть")
    public void deletePart(@PathVariable UUID id) {

        adminService.deletePart(id);
    }

    @GetMapping("/orders")
    @Operation(summary = "Получить все заказы")
    public List<?> getAllOrders() {

        return adminService.getAllOrders();
    }

    @PostMapping("/orders")
    @Operation(summary = "Создать заказ")
    public Order saveOrder(@RequestBody Order order) {
        return adminService.saveOrder(order);
    }

    @DeleteMapping("/orders/{id}")
    @Operation(summary = "Удалить заказ")
    public void deleteOrder(@PathVariable UUID id) {

        adminService.deleteOrder(id);
    }

    @GetMapping("/test-drive-requests")
    @Operation(summary = "Получить все заявки на тест-драйв")
    public List<?> getAllTestDriveRequests() {

        return adminService.getAllTestDriveRequests();
    }

    @PostMapping("/test-drive-requests")
    @Operation(summary = "Создать заявку на тест-драйв")
    public TestDriveRequest saveTestDriveRequest(@RequestBody TestDriveRequest request) {
        return adminService.saveTestDriveRequest(request);
    }

    @DeleteMapping("/test-drive-requests/{id}")
    @Operation(summary = "Удалить заявку на тест-драйв")
    public void deleteTestDriveRequest(@PathVariable UUID id) {

        adminService.deleteTestDriveRequest(id);
    }
}
