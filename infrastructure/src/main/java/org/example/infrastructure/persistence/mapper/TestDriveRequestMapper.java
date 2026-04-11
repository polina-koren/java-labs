package org.example.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.example.domain.testdrive.TestDriveRequest;
import org.example.domain.user.User;
import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TestDriveRequestMapper {

    private final CarMapper carMapper;

    private final UserMapper userMapper;

    public TestDriveRequestEntity toEntity(TestDriveRequest request) {
        TestDriveRequestEntity entity = new TestDriveRequestEntity();
        entity.setId(request.getId());
        entity.setClient(userMapper.toEntity(request.getClient()));
        entity.setCar(carMapper.toEntity(request.getCar()));
        entity.setRequestedDateTime(request.getRequestedDateTime());
        return entity;
    }

    public TestDriveRequest toDomain(TestDriveRequestEntity entity) {
        User client = userMapper.toDomain(entity.getClient());

        return new TestDriveRequest(
                entity.getId(),
                client,
                carMapper.toDomain(entity.getCar()),
                entity.getRequestedDateTime()
        );
    }
}
