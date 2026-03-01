package com.univerliga.feedback.security;

import com.univerliga.feedback.config.AppProperties;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class CurrentUserProvider {

    private final AppProperties appProperties;

    public CurrentUserProvider(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    public CurrentUser get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!(auth instanceof JwtAuthenticationToken jwtAuth)) {
            throw new IllegalStateException("JWT authentication required");
        }

        Jwt jwt = jwtAuth.getToken();
        String username = jwt.getClaimAsString("preferred_username");
        Set<String> roles = jwtAuth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        String personId = jwt.getClaimAsString("personId");
        if (personId == null || personId.isBlank()) {
            personId = resolveDevMapping(username);
        }

        String departmentId = jwt.getClaimAsString("departmentId");
        String teamId = jwt.getClaimAsString("teamId");
        if (departmentId == null || departmentId.isBlank()) {
            departmentId = "d_unknown";
        }
        if (teamId == null || teamId.isBlank()) {
            teamId = "t_unknown";
        }

        return new CurrentUser(username, personId, departmentId, teamId, roles);
    }

    private String resolveDevMapping(String username) {
        if (!appProperties.isDev()) {
            return "unknown_person";
        }
        Map<String, String> mapping = Map.of(
                "admin", "p_admin",
                "manager", "p_manager",
                "hr", "p_hr",
                "employee", "p_employee"
        );
        return mapping.getOrDefault(username, "p_" + username);
    }
}
