package org.example.infrastructure.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.contracts.grpc.car.CarInventoryServiceGrpc;
import org.example.contracts.grpc.car.GetAvailableCarByIdRequest;
import org.example.contracts.grpc.car.GetAvailableCarsRequest;
import org.example.domain.exception.CarInventoryUnavailableException;
import org.example.infrastructure.grpc.dto.AvailableCarDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class StorageCarGrpcClient {

    @GrpcClient("storage-service")
    private CarInventoryServiceGrpc.CarInventoryServiceBlockingStub stub;

    public List<AvailableCarDto> getCars() {

        try {

            var request = GetAvailableCarsRequest.newBuilder()
                    .build();

            log.info("Requesting available cars from storage-service");

            var response = stub
                    .withDeadlineAfter(1, TimeUnit.SECONDS)
                    .getAvailableCars(request);

            return response.getCarsList()
                    .stream()
                    .map(car -> new AvailableCarDto(
                            UUID.fromString(car.getId()),
                            car.getBrand(),
                            car.getModel(),
                            car.getYear(),
                            car.getColor(),
                            BigDecimal.valueOf(car.getPrice())
                    ))
                    .toList();

        } catch (StatusRuntimeException ex) {

            log.error("Storage service unavailable", ex);

            throw new CarInventoryUnavailableException(
                    "Storage service unavailable",
                    ex
            );
        }
    }

    public AvailableCarDto getCarById(UUID id) {

        var request = GetAvailableCarByIdRequest.newBuilder()
                .setId(id.toString())
                .build();

        log.info("Requesting car by id {} from storage-service", id);

        var response = stub.getAvailableCarById(request);

        var car = response.getCar();

        return new AvailableCarDto(
                UUID.fromString(car.getId()),
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                BigDecimal.valueOf(car.getPrice())
        );
    }
}
