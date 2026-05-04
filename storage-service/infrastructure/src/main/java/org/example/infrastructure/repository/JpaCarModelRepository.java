package org.example.infrastructure.repository;

import org.example.infrastructure.entity.CarModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaCarModelRepository extends JpaRepository<CarModelEntity, UUID> {
}
