package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.SystemAdministratorService;
import org.example.domain.car.Car;
import org.example.domain.order.Order;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.presentation.dto.CarResponseDto;
import org.example.presentation.mapper.CarDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<?>> getAllUsers() {

        return new ResponseEntity<>(adminService.getAllUsers(), HttpStatus.OK);
    }

    @PostMapping("/users")
    @Operation(summary = "Создать пользователя")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<Void> saveUser(@RequestBody Object user) {

        adminService.saveUser((org.example.domain.user.User) user);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/users/{id}")
    @Operation(summary = "Удалить пользователя")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id) {

        adminService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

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

        adminService.savePart((org.example.domain.part.Part) part);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @DeleteMapping("/parts/{id}")
    @Operation(summary = "Удалить запчасть")
    public ResponseEntity<Void> deletePart(@PathVariable UUID id) {

        adminService.deletePart(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/orders")
    @Operation(summary = "Получить все заказы")
    public ResponseEntity<List<?>> getAllOrders() {

        return new ResponseEntity<>(adminService.getAllOrders(), HttpStatus.OK);
    }

    @PostMapping("/orders")
    @Operation(summary = "Создать заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<Order> saveOrder(@RequestBody Order order) {

        return new ResponseEntity<>(adminService.saveOrder(order), HttpStatus.CREATED);
    }

    @DeleteMapping("/orders/{id}")
    @Operation(summary = "Удалить заказ")
    public ResponseEntity<Void> deleteOrder(@PathVariable UUID id) {

        adminService.deleteOrder(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/test-drive-requests")
    @Operation(summary = "Получить все заявки на тест-драйв")
    public ResponseEntity<List<?>> getAllTestDriveRequests() {

        return new ResponseEntity<>(adminService.getAllTestDriveRequests(), HttpStatus.OK);
    }

    @PostMapping("/test-drive-requests")
    @Operation(summary = "Создать заявку на тест-драйв")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заявка создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка данных")
    })
    public ResponseEntity<TestDriveRequest> saveTestDriveRequest(@RequestBody TestDriveRequest request) {

        return new ResponseEntity<>(adminService.saveTestDriveRequest(request), HttpStatus.CREATED);
    }

    @DeleteMapping("/test-drive-requests/{id}")
    @Operation(summary = "Удалить заявку на тест-драйв")
    public ResponseEntity<Void> deleteTestDriveRequest(@PathVariable UUID id) {

        adminService.deleteTestDriveRequest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
