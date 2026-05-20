package org.example.infrastructure.repository;

import org.example.infrastructure.entity.ProcessedMessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface JpaProcessedMessageRepository extends JpaRepository<ProcessedMessageEntity, UUID> {
}
