package org.example.domain.user;

import java.util.UUID;

public class User {

    private final UUID id;
    private final String fullName;
    private final UserRole role;

    public User(UUID id, String fullName, UserRole role) {
        if (id == null) {
            throw new IllegalArgumentException("User id cannot be null");
        }

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("User name cannot be empty");
        }

        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null");
        }

        this.id = id;
        this.fullName = fullName;
        this.role = role;
    }

    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public boolean isClient() {
        return role == UserRole.CLIENT;
    }

    public boolean isManager() {
        return role == UserRole.MANAGER;
    }

    public boolean isSystemAdministrator() {
        return role == UserRole.SYSTEM_ADMINISTRATOR;
    }

    public boolean isWarehouseAdministrator() {
        return role == UserRole.WAREHOUSE_ADMINISTRATOR;
    }
}
