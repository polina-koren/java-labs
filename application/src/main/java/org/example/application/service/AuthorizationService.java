package org.example.application.service;

import lombok.RequiredArgsConstructor;
import org.example.application.security.CurrentUserProvider;
import org.example.domain.exception.AccessDeniedException;
import org.example.domain.user.UserRole;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private final CurrentUserProvider currentUserProvider;

    public void checkAuthenticated() {
        String userId = currentUserProvider.getCurrentUserId();

        if (userId == null || userId.isBlank()) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkRole(UserRole... allowedRoles) {
        List<String> currentRoles = currentUserProvider.getCurrentUserRoles();

        if (currentRoles == null || currentRoles.isEmpty()) {
            throw new IllegalStateException("Access denied");
        }

        boolean allowed = Arrays.stream(allowedRoles)
                .map(role -> "ROLE_" + role.name())
                .anyMatch(currentRoles::contains);

        if (!allowed) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkOwner(String ownerId) {
        String currentUserId = currentUserProvider.getCurrentUserId();

        if (currentUserId == null || !currentUserId.equals(ownerId)) {
            throw new AccessDeniedException("Access denied");
        }
    }

    public void checkOwnerOrRole(String ownerId, UserRole... allowedRoles) {
        String currentUserId = currentUserProvider.getCurrentUserId();

        if (currentUserId != null && currentUserId.equals(ownerId)) {
            return;
        }

        checkRole(allowedRoles);
    }

    public boolean hasRole(UserRole role) {
        List<String> currentRoles = currentUserProvider.getCurrentUserRoles();

        if (currentRoles == null || currentRoles.isEmpty()) {
            return false;
        }

        return currentRoles.contains("ROLE_" + role.name());
    }
}
