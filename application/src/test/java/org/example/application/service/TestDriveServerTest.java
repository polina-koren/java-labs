package org.example.application.service;

import org.example.domain.car.Brand;
import org.example.domain.car.Car;
import org.example.domain.car.CarModel;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.InMemoryCarRepository;
import org.example.infrastructure.persistence.InMemoryTestDriveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TestDriveServerTest {

    private InMemoryTestDriveRequestRepository requestRepository;
    private InMemoryCarRepository carRepository;
    private TestDriveService testDriveService;

    private User client;
    private Car availableTestDriveCar;
    private Car unavailableCar;
    private Car notInTestDriveListCar;

    @BeforeEach
    void setUp() {
        requestRepository = new InMemoryTestDriveRequestRepository();
        carRepository = new InMemoryCarRepository();
        testDriveService = new TestDriveService(requestRepository, carRepository);

        client = new User(UUID.randomUUID(), "Ivan Client", UserRole.CLIENT);
        Brand brand = new Brand(UUID.randomUUID(), "BMW");
        CarModel model = new CarModel(
                UUID.randomUUID(), brand, "320i", "sedan", "petrol",
                184, 2.0, "automatic", "rear", new BigDecimal("3000000"));

        availableTestDriveCar = new Car(UUID.randomUUID(), model, "Black", true, true);
        unavailableCar = new Car(UUID.randomUUID(), model, "White", false, true);
        notInTestDriveListCar = new Car(UUID.randomUUID(), model, "Blue", true, false);

        carRepository.save(availableTestDriveCar);
        carRepository.save(unavailableCar);
        carRepository.save(notInTestDriveListCar);
    }

    @Test
    void createRequestShouldSaveRequestForValidData() {
        LocalDateTime requestedTime = LocalDateTime.now().plusDays(1);

        TestDriveRequest request = testDriveService.createRequest(client, availableTestDriveCar.getId(), requestedTime);

        assertEquals(client.getId(), request.getClient().getId());
        assertEquals(availableTestDriveCar.getId(), request.getCar().getId());
        assertEquals(1, requestRepository.findAll().size());
    }

    @Test
    void createRequestShouldThrowWhenClientIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.createRequest(null, availableTestDriveCar.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void createRequestShouldThrowWhenCarIsUnavailable() {
        assertThrows(IllegalStateException.class,
                () -> testDriveService.createRequest(client, unavailableCar.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void createRequestShouldThrowWhenCarIsNotAvailableForTestDrive() {
        assertThrows(IllegalStateException.class,
                () -> testDriveService.createRequest(client, notInTestDriveListCar.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void addCarToTestDriveListShouldUpdateAvailabilityFlag() {
        testDriveService.addCarToTestDriveList(notInTestDriveListCar.getId());

        assertTrue(carRepository.findById(notInTestDriveListCar.getId()).orElseThrow().isAvailableForTestDrive());
    }

    @Test
    void removeCarFromTestDriveListShouldUpdateAvailabilityFlag() {
        testDriveService.removeCarFromTestDriveList(availableTestDriveCar.getId());

        assertFalse(carRepository.findById(availableTestDriveCar.getId()).orElseThrow().isAvailableForTestDrive());
    }

    @Test
    void createRequestShouldThrowWhenUserIsNotClient() {
        User manager = new User(UUID.randomUUID(), "Alex Manager", UserRole.MANAGER);

        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.createRequest(manager, availableTestDriveCar.getId(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void createRequestShouldThrowWhenRequestedDateTimeIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.createRequest(client, availableTestDriveCar.getId(), null));
    }

    @Test
    void createRequestShouldThrowWhenCarDoesNotExist() {
        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.createRequest(client, UUID.randomUUID(), LocalDateTime.now().plusDays(1)));
    }

    @Test
    void getAllRequestsShouldReturnSavedRequests() {
        testDriveService.createRequest(client, availableTestDriveCar.getId(), LocalDateTime.now().plusDays(1));
        testDriveService.createRequest(client, availableTestDriveCar.getId(), LocalDateTime.now().plusDays(2));

        List<TestDriveRequest> requests = testDriveService.getAllRequests();

        assertEquals(2, requests.size());
    }

    @Test
    void addCarToTestDriveListShouldThrowWhenCarNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.addCarToTestDriveList(UUID.randomUUID()));
    }

    @Test
    void removeCarFromTestDriveListShouldThrowWhenCarNotFound() {
        assertThrows(IllegalArgumentException.class,
                () -> testDriveService.removeCarFromTestDriveList(UUID.randomUUID()));
    }
}
