package org.example.infrastructure.repository;

import org.example.infrastructure.entity.PartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaPartRepository extends JpaRepository<PartEntity, UUID> {
}
