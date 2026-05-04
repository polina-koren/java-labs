package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.car.Car;
import org.example.domain.exception.EntityNotFoundException;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.UserRole;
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

    private final AuthorizationService authorizationService;

    public TestDriveRequest createRequest(String ownerId, UUID carId, LocalDateTime requestedDateTime) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Owner id cannot be empty");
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
                ownerId,
                car,
                requestedDateTime
        );

        TestDriveRequestEntity saved = testDriveRequestRepository.save(
                testDriveRequestMapper.toEntity(request)
        );

        return testDriveRequestMapper.toDomain(saved);
    }

    public List<TestDriveRequest> getAllRequests() {

        authorizationService.checkRole(UserRole.MANAGER, UserRole.ADMIN);

        return testDriveRequestRepository.findAll()
                .stream()
                .map(testDriveRequestMapper::toDomain)
                .toList();
    }

    public void addCarToTestDriveList(UUID carId) {

        authorizationService.checkRole(UserRole.WAREHOUSE_ADMIN, UserRole.ADMIN);

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(entity);
        car.enableTestDrive();

        carRepository.save(carMapper.toEntity(car));
    }

    public void removeCarFromTestDriveList(UUID carId) {

        authorizationService.checkRole(UserRole.WAREHOUSE_ADMIN, UserRole.ADMIN);

        CarEntity entity = carRepository.findById(carId)
                .orElseThrow(() -> new EntityNotFoundException("Car not found"));

        Car car = carMapper.toDomain(entity);
        car.disableTestDrive();

        carRepository.save(carMapper.toEntity(car));
    }
}
