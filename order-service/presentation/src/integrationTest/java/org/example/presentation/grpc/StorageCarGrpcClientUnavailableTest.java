package org.example.presentation.grpc;

import org.example.domain.exception.CarInventoryUnavailableException;
import org.example.infrastructure.grpc.StorageCarGrpcClient;
import org.example.presentation.AbstractIntegrationTest;
import org.example.presentation.PresentationApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(
        classes = PresentationApplication.class,
        properties = {
                "grpc.client.storage-service.address=static://localhost:9999",
                "grpc.client.storage-service.negotiationType=plaintext"
        }
)
public class StorageCarGrpcClientUnavailableTest extends AbstractIntegrationTest {

    @Autowired
    private StorageCarGrpcClient client;

    @Test
    void shouldThrowExceptionWhenStorageServiceUnavailable() {

        assertThrows(
                CarInventoryUnavailableException.class,
                () -> client.getCars()
        );
    }
}
