package org.example.presentation.grpc;

import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.application.service.AvailableCarQueryService;
import org.example.contracts.grpc.car.*;

import java.util.UUID;

@RequiredArgsConstructor
@GrpcService
public class StorageCarInventoryGrpcService extends CarInventoryServiceGrpc.CarInventoryServiceImplBase {

    private final AvailableCarQueryService service;

    @Override
    public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {

        var cars = service.getAvailableCars();

        var responseBuilder = GetAvailableCarsResponse.newBuilder();

        cars.forEach(car ->
                responseBuilder.addCars(
                        CarInfo.newBuilder()
                                .setId(car.getId().toString())
                                .setBrand(car.getModel().getBrand().getName())
                                .setModel(car.getModel().getName())
                                .setColor(car.getColor())
                                .setPrice(car.getModel().getBasePrice().doubleValue())
                                .build()
                )
        );

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    public void getAvailableCarById(
            GetAvailableCarByIdRequest request,
            StreamObserver<GetAvailableCarByIdResponse> responseObserver
    ) {
        var car = service.getAvailableCarById(UUID.fromString(request.getId()));

        var response = GetAvailableCarByIdResponse.newBuilder()
                .setCar(
                        CarInfo.newBuilder()
                                .setId(car.getId().toString())
                                .setBrand(car.getModel().getBrand().getName())
                                .setModel(car.getModel().getName())
                                .setColor(car.getColor())
                                .setPrice(car.getModel().getBasePrice().doubleValue())
                                .build()
                )
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
