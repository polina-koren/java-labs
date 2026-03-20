package org.example.infrastructure.persistence;

import org.example.application.repository.TestDriveRequestRepository;
import org.example.domain.testdrive.TestDriveRequest;

import java.util.*;

public class InMemoryTestDriveRequestRepository implements TestDriveRequestRepository {

    private final Map<UUID, TestDriveRequest> storage = new HashMap<>();

    @Override
    public TestDriveRequest save(TestDriveRequest request) {
        storage.put(request.getId(), request);
        return request;
    }

    @Override
    public Optional<TestDriveRequest> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }
}
