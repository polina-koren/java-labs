package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.infrastructure.entity.CarEntity;
import org.example.infrastructure.repository.JpaCarRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AvailableCarQueryService {

    private final JpaCarRepository repository;

    public List<CarEntity> getAvailableCars() {
        return repository.findAllByAvailableTrue();
    }

    public CarEntity getAvailableCarById(UUID id) {
        return repository.findByIdAndAvailableTrue(id)
                .orElseThrow();
    }
}
