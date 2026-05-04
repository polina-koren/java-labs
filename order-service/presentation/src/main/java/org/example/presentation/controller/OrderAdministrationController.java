package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.OrderAdministrationService;
import org.example.domain.order.Order;
import org.example.domain.testdrive.TestDriveRequest;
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
public class OrderAdministrationController {

    private final OrderAdministrationService adminService;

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
