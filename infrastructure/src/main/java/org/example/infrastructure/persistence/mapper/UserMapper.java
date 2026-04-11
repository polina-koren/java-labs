package org.example.infrastructure.persistence.mapper;

import org.example.domain.user.User;
import org.example.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserEntity toEntity(User user) {

        UserEntity entity = new UserEntity();

        entity.setId(user.getId());
        entity.setFullName(user.getFullName());
        entity.setRole(user.getRole());

        return entity;
    }

    public User toDomain(UserEntity entity) {

        return new User(
                entity.getId(),
                entity.getFullName(),
                entity.getRole()
        );
    }
}
