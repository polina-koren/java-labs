package org.example.infrastructure.persistence.repository;

import org.example.infrastructure.persistence.entity.ProcessedMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaProcessedMessageRepository extends JpaRepository<ProcessedMessageEntity, UUID> {
}
