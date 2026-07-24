package com.ifba.portaltcc.identity.user;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class PortalUserPrincipal implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String subject;
    private final String email;
    private final String displayName;
    private final String passwordHash;
    private final boolean enabled;

    private PortalUserPrincipal(
            String subject,
            String email,
            String displayName,
            String passwordHash,
            boolean enabled) {
        this.subject = subject;
        this.email = email;
        this.displayName = displayName;
        this.passwordHash = passwordHash;
        this.enabled = enabled;
    }

    public static PortalUserPrincipal from(IdentityUser user) {
        return new PortalUserPrincipal(
                user.getSubject(),
                user.getEmail(),
                user.getDisplayName(),
                user.getPasswordHash(),
                user.isEnabled());
    }

    public String subject() {
        return subject;
    }

    public String email() {
        return email;
    }

    public String displayName() {
        return displayName;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
