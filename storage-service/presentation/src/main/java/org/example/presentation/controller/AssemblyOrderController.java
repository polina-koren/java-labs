package org.example.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.example.application.service.AssemblyOrderService;
import org.example.domain.assembly.AssemblyOrder;
import org.example.presentation.dto.AssemblyOrderCreateRequestDto;
import org.example.presentation.dto.AssemblyOrderResponseDto;
import org.example.presentation.dto.AssemblyOrderUpdateRequestDto;
import org.example.presentation.mapper.AssemblyOrderDtoMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@PreAuthorize("hasAnyRole('WAREHOUSE_ADMIN', 'ADMIN')")
@RestController
@RequestMapping("/api/assembly-orders")
@RequiredArgsConstructor
@Tag(name = "Assembly Orders", description = "Внутренние складские заказы на сборку")
public class AssemblyOrderController {

    private final AssemblyOrderService assemblyOrderService;

    private final AssemblyOrderDtoMapper assemblyOrderDtoMapper;

    @PostMapping
    @Operation(summary = "Создать заказ на сборку")
    @ApiResponse(responseCode = "201", description = "Заказ на сборку создан")
    public ResponseEntity<AssemblyOrderResponseDto> create(@RequestBody AssemblyOrderCreateRequestDto request) {
        AssemblyOrder order = assemblyOrderService.create(
                request.getSourceOrderId(),
                request.getSourceOrderType(),
                request.getCarId(),
                request.getCarModelId(),
                request.getRequiredComponentIds(),
                request.getWarehouseEmployeeId()
        );

        return new ResponseEntity<>(assemblyOrderDtoMapper.toDto(order), HttpStatus.CREATED);
    }

    @GetMapping
    @Operation(summary = "Получить список заказов на сборку")
    @ApiResponse(responseCode = "200", description = "Список заказов на сборку")
    public ResponseEntity<List<AssemblyOrderResponseDto>> getAll() {
        return new ResponseEntity<>(
                assemblyOrderService.getAll()
                        .stream()
                        .map(assemblyOrderDtoMapper::toDto)
                        .toList(),
                HttpStatus.OK
        );
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить заказ на сборку по id")
    @ApiResponse(responseCode = "200", description = "Заказ на сборку найден")
    public ResponseEntity<AssemblyOrderResponseDto> getById(@PathVariable UUID id) {
        return new ResponseEntity<>(
                assemblyOrderDtoMapper.toDto(assemblyOrderService.getById(id)),
                HttpStatus.OK
        );
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить заказ на сборку")
    @ApiResponse(responseCode = "200", description = "Заказ на сборку обновлён")
    public ResponseEntity<AssemblyOrderResponseDto> update(
            @PathVariable UUID id,
            @RequestBody AssemblyOrderUpdateRequestDto request
    ) {
        AssemblyOrder order = assemblyOrderService.update(
                id,
                request.getCarId(),
                request.getCarModelId(),
                request.getRequiredComponentIds(),
                request.getWarehouseEmployeeId(),
                request.getStatus()
        );

        return new ResponseEntity<>(assemblyOrderDtoMapper.toDto(order), HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить заказ на сборку")
    @ApiResponse(responseCode = "204", description = "Заказ на сборку удалён")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        assemblyOrderService.delete(id);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
