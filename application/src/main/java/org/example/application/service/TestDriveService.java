package org.example.application.service;

import org.example.domain.car.Car;
import org.example.application.repository.CarRepository;
import org.example.application.repository.TestDriveRequestRepository;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TestDriveService {

    private final TestDriveRequestRepository testDriveRequestRepository;
    private final CarRepository carRepository;

    public TestDriveService(
            TestDriveRequestRepository testDriveRequestRepository,
            CarRepository carRepository
    ) {
        this.testDriveRequestRepository = testDriveRequestRepository;
        this.carRepository = carRepository;
    }

    public TestDriveRequest createRequest(User client, UUID carId, LocalDateTime requestedDateTime) {

        if (client == null) {
            throw new IllegalArgumentException("Client cannot be null");
        }

        if (!client.isClient()) {
            throw new IllegalArgumentException("User must have client role");
        }

        if (requestedDateTime == null) {
            throw new IllegalArgumentException("Requested date time cannot be null");
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        if (!car.isAvailable()) {
            throw new IllegalStateException("Car is not available");
        }

        if (!car.isAvailableForTestDrive()) {
            throw new IllegalStateException("Car is not available for test drive");
        }

        TestDriveRequest request = new TestDriveRequest(
                UUID.randomUUID(),
                client,
                car,
                requestedDateTime
        );

        return testDriveRequestRepository.save(request);
    }

    public List<TestDriveRequest> getAllRequests() {
        return testDriveRequestRepository.findAll();
    }

    public void addCarToTestDriveList(UUID carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        car.setAvailableForTestDrive(true);
        carRepository.save(car);
    }

    public void removeCarFromTestDriveList(UUID carId) {
        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Car not found"));

        car.setAvailableForTestDrive(false);
        carRepository.save(car);
    }
}
