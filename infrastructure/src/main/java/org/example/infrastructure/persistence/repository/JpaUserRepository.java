package org.example.infrastructure.persistence.repository;

import org.example.domain.user.UserRole;
import org.example.infrastructure.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JpaUserRepository extends JpaRepository<UserEntity, UUID> {

    List<UserEntity> findAllByRole(UserRole role);
}
