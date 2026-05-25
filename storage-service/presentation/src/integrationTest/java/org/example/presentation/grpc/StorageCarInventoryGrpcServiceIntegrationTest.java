package org.example.presentation.grpc;

import net.devh.boot.grpc.client.inject.GrpcClient;
import org.example.contracts.grpc.car.CarInventoryServiceGrpc;
import org.example.contracts.grpc.car.GetAvailableCarsRequest;
import org.example.presentation.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        properties = {
                "grpc.server.inProcessName=test",
                "grpc.server.port=-1",
                "grpc.client.test.address=in-process:test",
                "grpc.client.test.negotiationType=plaintext"
        }
)
public class StorageCarInventoryGrpcServiceIntegrationTest extends AbstractIntegrationTest {

    @GrpcClient("test")
    private CarInventoryServiceGrpc.CarInventoryServiceBlockingStub stub;

    @Test
    void shouldReturnAvailableCars() {

        var request = GetAvailableCarsRequest.newBuilder()
                .build();

        var response = stub.getAvailableCars(request);

        assertNotNull(response);
    }
}
