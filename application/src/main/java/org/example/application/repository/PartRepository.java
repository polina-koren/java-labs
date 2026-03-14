package org.example.application.repository;

import org.example.domain.part.Part;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PartRepository {

    Part save(Part part);

    Optional<Part> findById(UUID id);

    List<Part> findAll();

    void deleteById(UUID id);
}
