package org.example.infrastructure.persistence.repository;

import org.example.infrastructure.persistence.entity.CarConfigurationModelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaCarConfigurationModelReporitory extends JpaRepository<CarConfigurationModelEntity, UUID> {

    Optional<CarConfigurationModelEntity> findByCarModelName(String name);
}
