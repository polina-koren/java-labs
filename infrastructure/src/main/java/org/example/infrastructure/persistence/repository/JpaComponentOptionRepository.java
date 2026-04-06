package org.example.infrastructure.persistence.repository;

import org.example.infrastructure.persistence.entity.ComponentOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaComponentOptionRepository extends JpaRepository<ComponentOptionEntity, UUID> {
}
