package org.example.infrastructure.persistence;

import org.example.domain.part.Part;
import org.example.application.repository.PartRepository;

import java.util.*;

public class InMemoryPartRepository implements PartRepository {

    private final Map<UUID, Part> storage = new HashMap<>();

    @Override
    public Part save(Part part) {
        storage.put(part.getId(), part);
        return part;
    }

    @Override
    public Optional<Part> findById(UUID id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Part> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void deleteById(UUID id) {
        storage.remove(id);
    }
}
