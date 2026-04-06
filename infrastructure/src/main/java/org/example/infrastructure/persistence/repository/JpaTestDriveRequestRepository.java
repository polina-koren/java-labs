package org.example.infrastructure.persistence.repository;

import org.example.infrastructure.persistence.entity.TestDriveRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface JpaTestDriveRequestRepository extends JpaRepository<TestDriveRequestEntity, UUID> {
}
