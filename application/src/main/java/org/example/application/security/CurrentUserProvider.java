package org.example.application.security;

import org.example.domain.user.UserRole;

import java.util.List;

public interface CurrentUserProvider {

    String getCurrentUserId();

    List<String> getCurrentUserRoles();
}
