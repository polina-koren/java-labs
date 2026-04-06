package org.example.presentation.mapper;

import org.example.domain.testdrive.TestDriveRequest;
import org.example.presentation.dto.TestDriveRequestResponseDto;
import org.springframework.stereotype.Component;

@Component
public class TestDriveRequestDtoMapper {

    public TestDriveRequestResponseDto toDto(TestDriveRequest request) {

        return new TestDriveRequestResponseDto(
                request.getId(),
                request.getClient().getId(),
                request.getCar().getId(),
                request.getRequestedDateTime()
        );
    }
}
