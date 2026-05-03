package org.example.infrastructure.repository;

import org.example.domain.assembly.SourceOrderType;
import org.example.infrastructure.entity.AssemblyOrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface JpaAssemblyOrderRepository extends JpaRepository<AssemblyOrderEntity, UUID> {

    List<AssemblyOrderEntity> findAllByRemovedFalse();

    Optional<AssemblyOrderEntity> findByIdAndRemovedFalse(UUID id);

    Optional<AssemblyOrderEntity> findBySourceOrderIdAndSourceOrderTypeAndRemovedFalse(
            UUID sourceOrderId,
            SourceOrderType sourceOrderType
    );

    boolean existsBySourceOrderIdAndSourceOrderTypeAndRemovedFalse(
            UUID sourceOrderId,
            SourceOrderType sourceOrderType
    );
}
