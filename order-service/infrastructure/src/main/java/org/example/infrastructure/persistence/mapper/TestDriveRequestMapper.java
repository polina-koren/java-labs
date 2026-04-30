package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDriveRequestMapper {

    private final CarMapper carMapper;

    public TestDriveRequestEntity toEntity(TestDriveRequest request) {
        TestDriveRequestEntity entity = new TestDriveRequestEntity();
        entity.setId(request.getId());
        entity.setOwnerId(request.getOwnerId());
        entity.setCar(carMapper.toEntity(request.getCar()));
        entity.setRequestedDateTime(request.getRequestedDateTime());
        return entity;
    }

    public TestDriveRequest toDomain(TestDriveRequestEntity entity) {

        return new TestDriveRequest(
                entity.getId(),
                entity.getOwnerId(),
                carMapper.toDomain(entity.getCar()),
                entity.getRequestedDateTime()
        );
    }
}
