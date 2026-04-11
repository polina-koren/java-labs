package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;
import org.example.infrastructure.persistence.entity.CarEntity;
import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.example.infrastructure.persistence.mapper.CarMapper;
import org.example.infrastructure.persistence.mapper.TestDriveRequestMapper;
import org.example.infrastructure.persistence.repository.JpaCarRepository;
import org.example.infrastructure.persistence.repository.JpaTestDriveRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TestDriveService {

    private final JpaTestDriveRequestRepository testDriveRequestRepository;
    private final JpaCarRepository carRepository;

    private final CarMapper carMapper;

    private final TestDriveRequestMapper testDriveRequestMapper;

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

        CarEntity carEntity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(carEntity);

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

        TestDriveRequestEntity saved = testDriveRequestRepository.save(
                testDriveRequestMapper.toEntity(request)
        );

        return testDriveRequestMapper.toDomain(saved);
    }

    public List<TestDriveRequest> getAllRequests() {

        return testDriveRequestRepository.findAll()
                .stream()
                .map(testDriveRequestMapper::toDomain)
                .toList();
    }

    public void addCarToTestDriveList(UUID carId) {

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(entity);
        car.enableTestDrive();

        carRepository.save(carMapper.toEntity(car));
    }

    public void removeCarFromTestDriveList(UUID carId) {

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(entity);
        car.disableTestDrive();

        carRepository.save(carMapper.toEntity(car));
    }
}
