package com.example.common.security;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public final class SecurityUserDetailsFactory {

    private SecurityUserDetailsFactory() {
    }

    public static UserDetails create(String username,
                                     String password,
                                     String roleName,
                                     boolean accountLocked,
                                     boolean disabled) {
        return org.springframework.security.core.userdetails.User
            .withUsername(username)
            .password(password)
            .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + roleName)))
            .accountExpired(false)
            .accountLocked(accountLocked)
            .credentialsExpired(false)
            .disabled(disabled)
            .build();
    }
}
