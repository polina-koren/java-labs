package org.example.infrastructure.repository;

import org.example.infrastructure.entity.CarConfigurationModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCarConfigurationModelRepository extends JpaRepository<CarConfigurationModelEntity, UUID> {

    Optional<CarConfigurationModelEntity> findByCarModelName(String name);
}
