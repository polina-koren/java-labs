package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.OrderService;
import org.example.domain.order.Order;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.presentation.dto.OrderCreateRequestDto;
import org.example.presentation.dto.OrderResponseDto;
import org.example.presentation.mapper.OrderDtoMapper;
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

    @PostMapping
    @Operation(summary = "Создать заказ", description = "Создание заказа типа STOCK или CUSTOM")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка в данных")
    })
    public OrderResponseDto createOrder(@RequestBody OrderCreateRequestDto dto) {

        User client = new User(
                dto.getClientId(),
                "test-user",
                UserRole.CLIENT
        );

        Order order;

        if ("STOCK".equalsIgnoreCase(dto.getType())) {

            order = orderService.createStockOrder(client, dto.getCarId());

        } else if ("CUSTOM".equalsIgnoreCase(dto.getType())) {

            order = orderService.createCustomOrder(client, dto.getConfigurationModelId());

        } else {
            throw new IllegalArgumentException("Unknown order type");
        }

        return orderDtoMapper.toDto(order);
    }

    @GetMapping
    @Operation(summary = "Получить список заказов")
    @ApiResponse(responseCode = "200", description = "Список заказов")
    public List<OrderResponseDto> getAllOrders() {

        return orderService.getAllOrders()
                .stream()
                .map(orderDtoMapper::toDto)
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ по id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Заказ найден"),
            @ApiResponse(responseCode = "404", description = "Заказ не найден")
    })
    public OrderResponseDto getOrderById(@PathVariable UUID id) {

        return orderDtoMapper.toDto(
                orderService.getAllOrders().stream()
                        .filter(o -> o.getId().equals(id))
                        .findFirst()
                        .orElseThrow()
        );
    }

    @PostMapping("/{orderId}/assign-manager/{managerId}")
    @Operation(summary = "Назначить менеджера на заказ")
    public void assignManager(@PathVariable UUID orderId,
                              @PathVariable UUID managerId) {

        User manager = new User(
                managerId,
                "manager-user",
                UserRole.MANAGER
        );

        orderService.assignManager(orderId, manager);
    }

    @PostMapping("/{orderId}/pay")
    @Operation(summary = "Оплатить заказ")
    public void pay(@PathVariable UUID orderId) {

        try {
            orderService.payStockOrder(orderId);
        } catch (Exception e) {
            orderService.payCustomOrder(orderId);
        }
    }

    @PostMapping("/{orderId}/complete")
    @Operation(summary = "Завершить заказ")
    public void complete(@PathVariable UUID orderId) {

        try {
            orderService.completeStockOrder(orderId);
        } catch (Exception e) {
            orderService.completeCustomOrder(orderId);
        }
    }

    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Отменить заказ")
    public void cancel(@PathVariable UUID orderId) {

        try {
            orderService.cancelStockOrder(orderId);
        } catch (Exception e) {
            orderService.cancelCustomOrder(orderId);
        }
    }

    @PostMapping("/{orderId}/stock/ready-for-delivery")
    @Operation(summary = "Пометить stock-заказ как готовый к выдаче")
    public void markStockReady(@PathVariable UUID orderId) {

        orderService.markStockOrderReadyForDelivery(orderId);
    }

    @PostMapping("/{orderId}/custom/ready-for-delivery")
    @Operation(summary = "Пометить custom-заказ как готовый к выдаче")
    public void markCustomReady(@PathVariable UUID orderId) {

        orderService.markCustomOrderReadyForDelivery(orderId);
    }

    @PostMapping("/{orderId}/custom/awaiting-car-delivery")
    @Operation(summary = "Перевести custom-заказ в ожидание доставки авто")
    public void moveCustomToAwaitingDelivery(@PathVariable UUID orderId) {

        orderService.moveCustomOrderToAwaitingCarDelivery(orderId);
    }
}
