package org.example.infrastructure.repository;

import org.example.infrastructure.entity.OutboxEventEntity;
import org.example.infrastructure.entity.OutboxEventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaOutboxEventRepository extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findTop20ByStatusOrderByCreatedAtAsc(OutboxEventStatus status);
}
