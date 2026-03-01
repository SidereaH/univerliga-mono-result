package com.univerliga.feedback.security;

import java.util.Set;

public record CurrentUser(String username, String personId, String departmentId, String teamId, Set<String> roles) {

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
