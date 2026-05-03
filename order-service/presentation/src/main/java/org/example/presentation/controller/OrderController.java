package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.OrderService;
import org.example.domain.order.Order;
import org.example.presentation.dto.OrderCreateRequestDto;
import org.example.presentation.dto.OrderResponseDto;
import org.example.presentation.mapper.OrderDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Работа с заказами")
public class OrderController {

    private final OrderService orderService;
    private final OrderDtoMapper orderDtoMapper;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping
    @Operation(summary = "Создать заказ", description = "Создание заказа типа STOCK или CUSTOM")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка в данных")
    })
    public ResponseEntity<OrderResponseDto> createOrder(@RequestBody OrderCreateRequestDto dto) {

        Order order;

        if ("STOCK".equalsIgnoreCase(dto.getType())) {

            order = orderService.createStockOrder(dto.getCarId());

        } else if ("CUSTOM".equalsIgnoreCase(dto.getType())) {

            order = orderService.createCustomOrder(
                    dto.getConfigurationModelId(),
                    dto.getSelectedOptionIds()
            );

        } else {
            throw new IllegalArgumentException("Unknown order type");
        }

        return new ResponseEntity<>(orderDtoMapper.toDto(order), HttpStatus.CREATED);
    }

    @PreAuthorize("hasAnyRole('USER', 'MANAGER', 'ADMIN')")
    @GetMapping
    @Operation(summary = "Получить список заказов")
    @ApiResponse(responseCode = "200", description = "Список заказов")
    public ResponseEntity<List<OrderResponseDto>> getAllOrders() {

        return new ResponseEntity<>(orderService.getAllOrders()
                .stream()
                .map(orderDtoMapper::toDto)
                .toList(), HttpStatus.OK);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or @currentUserService.getCurrentUserId() == @orderService.getOwnerId(#id)")
    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ найден"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    public ResponseEntity<OrderResponseDto> getOrderById(@PathVariable UUID id) {

        return new ResponseEntity<>(
                orderDtoMapper.toDto(orderService.getOrderById(id)),
                HttpStatus.OK
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{orderId}/assign-manager/{managerId}")
    @Operation(summary = "Назначить менеджера на заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Менеджер назначен"),
            @ApiResponse(responseCode = "404", description = "Заказ или менеджер не найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный переход состояния")
    })
    public ResponseEntity<Void> assignManager(@PathVariable UUID orderId, @PathVariable String managerId) {

        orderService.assignManager(orderId, managerId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasRole('ADMIN') or @currentUserService.getCurrentUserId() == @orderService.getOwnerId(#orderId)")
    @PostMapping("/{orderId}/pay")
    @Operation(summary = "Оплатить заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Заказ оплачен"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
            @ApiResponse(responseCode = "400", description = "Операция недоступна")
    })
    public ResponseEntity<Void> pay(@PathVariable UUID orderId) {

        try {
            orderService.payStockOrder(orderId);
        } catch (Exception e) {
            orderService.payCustomOrder(orderId);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @PostMapping("/{orderId}/complete")
    @Operation(summary = "Завершить заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Заказ завершён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
            @ApiResponse(responseCode = "400", description = "Операция недоступна")
    })
    public ResponseEntity<Void> complete(@PathVariable UUID orderId) {

        try {
            orderService.completeStockOrder(orderId);
        } catch (Exception e) {
            orderService.completeCustomOrder(orderId);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN') or @currentUserService.getCurrentUserId() == @orderService.getOwnerId(#orderId)")
    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Отменить заказ")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Заказ отменён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
            @ApiResponse(responseCode = "400", description = "Операция недоступна")
    })
    public ResponseEntity<Void> cancel(@PathVariable UUID orderId) {

        try {
            orderService.cancelStockOrder(orderId);
        } catch (Exception e) {
            orderService.cancelCustomOrder(orderId);
        }

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/{orderId}/stock/ready-for-delivery")
    @Operation(summary = "Пометить stock-заказ как готовый к выдаче")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Статус обновлён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
    })
    public ResponseEntity<Void> markStockReady(@PathVariable UUID orderId) {

        orderService.markStockOrderReadyForDelivery(orderId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
    @PostMapping("/{orderId}/custom/ready-for-delivery")
    @Operation(summary = "Пометить custom-заказ как готовый к выдаче")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Статус обновлён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
    })
    public ResponseEntity<Void> markCustomReady(@PathVariable UUID orderId) {

        orderService.markCustomOrderReadyForDelivery(orderId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @PostMapping("/{orderId}/custom/awaiting-car-delivery")
    @Operation(summary = "Перевести custom-заказ в ожидание доставки авто")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Статус обновлён"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден"),
    })
    public ResponseEntity<Void> moveCustomToAwaitingDelivery(@PathVariable UUID orderId) {

        orderService.moveCustomOrderToAwaitingCarDelivery(orderId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
