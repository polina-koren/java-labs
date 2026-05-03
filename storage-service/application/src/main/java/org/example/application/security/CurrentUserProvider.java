package org.example.application.security;

import java.util.List;

public interface CurrentUserProvider {

    String getCurrentUserId();

    List<String> getCurrentUserRoles();
}
