package com.Project.Service_Management.Entity;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Handle role names - ensure they have ROLE_ prefix (but don't double-add it)
        // Convert to uppercase for case-insensitive matching
        Collection<? extends GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> {
                    String roleName = role.getName().toUpperCase();
                    System.out.println(roleName);
                    // If role already starts with ROLE_, use it as-is, otherwise add the prefix
                    //String authority = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
                    //System.out.println("🔐 Creating authority: " + authority + " from role: " + role.getName());
                    return new SimpleGrantedAuthority(roleName);
                })
                .toList();
        System.out.println("✅ Total authorities: " + authorities.size());
        return authorities;
    }

    @Override
    public String getUsername() {
        return user.getEmail(); // email as username
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public boolean isEnabled() {
        return user.isActive();
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
}
