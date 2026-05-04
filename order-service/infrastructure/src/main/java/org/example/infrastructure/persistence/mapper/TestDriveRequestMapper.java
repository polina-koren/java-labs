package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDriveRequestMapper {

    public TestDriveRequestEntity toEntity(TestDriveRequest request) {
        TestDriveRequestEntity entity = new TestDriveRequestEntity();
        entity.setId(request.getId());
        entity.setOwnerId(request.getOwnerId());
        entity.setCarId(request.getCarId());
        entity.setRequestedDateTime(request.getRequestedDateTime());
        return entity;
    }

    public TestDriveRequest toDomain(TestDriveRequestEntity entity) {

        return new TestDriveRequest(
                entity.getId(),
                entity.getOwnerId(),
                entity.getCarId(),
                entity.getRequestedDateTime()
        );
    }
}
