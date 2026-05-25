package org.example.presentation.grpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.example.contracts.grpc.car.CarInfo;
import org.example.contracts.grpc.car.CarInventoryServiceGrpc;
import org.example.contracts.grpc.car.GetAvailableCarsRequest;
import org.example.contracts.grpc.car.GetAvailableCarsResponse;
import org.example.infrastructure.grpc.StorageCarGrpcClient;
import org.example.presentation.AbstractIntegrationTest;
import org.example.presentation.PresentationApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(
        classes = {PresentationApplication.class,
                StorageCarGrpcClientIntegrationTest.class},
        properties = {
                "grpc.server.inProcessName=test",
                "grpc.server.port=-1",
                "grpc.client.storage-service.address=in-process:test",
                "grpc.client.storage-service.negotiationType=plaintext"
        }
)
public class StorageCarGrpcClientIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private StorageCarGrpcClient client;

    @Test
    void shouldGetCarsFromGrpcServer() {

        var cars = client.getCars();

        assertFalse(cars.isEmpty());
    }

    @GrpcService
    static class TestGrpcService extends CarInventoryServiceGrpc.CarInventoryServiceImplBase {

        @Override
        public void getAvailableCars(
                GetAvailableCarsRequest request,
                StreamObserver<GetAvailableCarsResponse> responseObserver
        ) {

            var response = GetAvailableCarsResponse.newBuilder()
                    .addCars(
                            CarInfo.newBuilder()
                                    .setId("11111111-1111-1111-1111-111111111111")
                                    .setBrand("BMW")
                                    .setModel("M5")
                                    .setYear(2024)
                                    .setColor("Black")
                                    .setPrice(100000)
                                    .build()
                    )
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        }
    }
}
