package org.example.infrastructure.persistence.repository;

import org.example.infrastructure.persistence.entity.BrandEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaBrandRepository extends JpaRepository<BrandEntity, UUID> {

    Optional<BrandEntity> findByName(String name);
}
