package org.example.infrastructure.repository;

import org.example.infrastructure.entity.CarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCarRepository extends JpaRepository<CarEntity, UUID>, JpaSpecificationExecutor<CarEntity> {
    List<CarEntity> findAllByAvailableTrue();

    Optional<CarEntity> findByIdAndAvailableTrue(UUID id);
}
