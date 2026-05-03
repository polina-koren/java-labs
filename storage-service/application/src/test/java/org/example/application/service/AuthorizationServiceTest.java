package org.example.application.service;

import org.example.application.security.CurrentUserProvider;
import org.example.domain.exception.AccessDeniedException;
import org.example.domain.user.UserRole;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class AuthorizationServiceTest {

    @Test
    void checkAuthenticatedShouldPassWhenUserIdExists() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        service.checkAuthenticated();
    }

    @Test
    void checkAuthenticatedShouldDenyWhenUserIdIsBlank() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("", List.of("ROLE_USER"))
        );

        assertThatThrownBy(service::checkAuthenticated)
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied");
    }

    @Test
    void checkRoleShouldPassWhenUserHasAllowedRole() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("manager-1", List.of("ROLE_MANAGER"))
        );

        service.checkRole(UserRole.MANAGER, UserRole.ADMIN);
    }

    @Test
    void checkRoleShouldDenyWhenUserDoesNotHaveAllowedRole() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        assertThatThrownBy(() -> service.checkRole(UserRole.MANAGER, UserRole.ADMIN))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied");
    }

    @Test
    void checkOwnerShouldPassWhenCurrentUserIsOwner() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        service.checkOwner("user-1");
    }

    @Test
    void checkOwnerShouldDenyWhenCurrentUserIsNotOwner() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        assertThatThrownBy(() -> service.checkOwner("user-2"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied");
    }

    @Test
    void checkOwnerOrRoleShouldPassWhenCurrentUserIsOwner() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        service.checkOwnerOrRole("user-1", UserRole.MANAGER, UserRole.ADMIN);
    }

    @Test
    void checkOwnerOrRoleShouldPassWhenCurrentUserHasAllowedRole() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("manager-1", List.of("ROLE_MANAGER"))
        );

        service.checkOwnerOrRole("user-1", UserRole.MANAGER, UserRole.ADMIN);
    }

    @Test
    void checkOwnerOrRoleShouldDenyWhenUserIsNotOwnerAndHasNoAllowedRole() {
        AuthorizationService service = new AuthorizationService(
                new FakeCurrentUserProvider("user-1", List.of("ROLE_USER"))
        );

        assertThatThrownBy(() -> service.checkOwnerOrRole("user-2", UserRole.MANAGER, UserRole.ADMIN))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Access denied");
    }

    private record FakeCurrentUserProvider(
            String currentUserId,
            List<String> currentUserRoles
    ) implements CurrentUserProvider {

        @Override
        public String getCurrentUserId() {
            return currentUserId;
        }

        @Override
        public List<String> getCurrentUserRoles() {
            return currentUserRoles;
        }
    }
}
