package org.example.application.repository;

import org.example.domain.user.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(UUID id);

    List<User> findAll();

    List<User> findAllManagers();

    void deleteById(UUID id);
}
