package com.rpg.lobby.api.security;

import jakarta.ws.rs.core.SecurityContext;

import java.security.Principal;

public class PlayerSecurityContext implements SecurityContext {
    private final Principal principal;
    private final boolean secure;

    public PlayerSecurityContext(String playerId, boolean secure) {
        this.principal = () -> playerId;
        this.secure = secure;
    }

    @Override
    public Principal getUserPrincipal() {
        return principal;
    }

    @Override
    public boolean isUserInRole(String role) {
        return false;
    }

    @Override
    public boolean isSecure() {
        return secure;
    }

    @Override
    public String getAuthenticationScheme() {
        return "Bearer";
    }
}
