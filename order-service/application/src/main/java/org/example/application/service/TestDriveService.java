package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.example.infrastructure.persistence.mapper.TestDriveRequestMapper;
import org.example.infrastructure.persistence.repository.JpaTestDriveRequestRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TestDriveService {

    private final JpaTestDriveRequestRepository testDriveRequestRepository;

    private final TestDriveRequestMapper testDriveRequestMapper;

    private final AuthorizationService authorizationService;

    public TestDriveRequest createRequest(String ownerId, UUID carId, LocalDateTime requestedDateTime) {

        authorizationService.checkRole(UserRole.USER, UserRole.ADMIN);

        if (ownerId == null || ownerId.isBlank()) {
            throw new IllegalArgumentException("Owner id cannot be empty");
        }

        if (carId == null) {
            throw new IllegalArgumentException("Car id cannot be null");
        }

        if (requestedDateTime == null) {
            throw new IllegalArgumentException("Requested date time cannot be null");
        }

        TestDriveRequest request = new TestDriveRequest(
                UUID.randomUUID(),
                ownerId,
                carId,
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
}
