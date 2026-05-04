package org.example.presentation.config.security;

import org.example.application.security.CurrentUserProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
public class CurrentUserService implements CurrentUserProvider {

    public String getCurrentUserId() {
        Jwt  jwt = getCurrentJwt();
        return jwt.getSubject();
    }

    public String getCurrentUsername() {
        Jwt jwt = getCurrentJwt();

        String preferredUsername = jwt.getClaimAsString("preferred_username");
        return preferredUsername != null ? preferredUsername : jwt.getSubject();
    }

    @Override
    public List<String> getCurrentUserRoles() {
        Authentication authentication = getAuthentication();

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        return authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .toList();
    }

    private Authentication getAuthentication() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null) {
            throw new IllegalStateException("No authentication found in security context");
        }

        return authentication;
    }

    private Jwt getCurrentJwt() {
        Authentication authentication = getAuthentication();

        Object principal = authentication.getPrincipal();
        if (principal instanceof Jwt jwt) {
            return jwt;
        }

        throw new IllegalStateException("Current principal is not a JWT");
    }
}
