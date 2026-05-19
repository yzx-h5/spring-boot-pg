package com.example.service;

import com.example.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service("userAccess")
public class UserAccessService {

  private final UserRepository userRepository;

  public UserAccessService(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  public boolean canAccessUser(Long userId, Authentication authentication) {
    if (userId == null || authentication == null || !authentication.isAuthenticated()) {
      return false;
    }
    if (isAdmin(authentication)) {
      return true;
    }
    String username = authentication.getName();
    return userRepository.findById(userId)
        .map(user -> user.getUsername().equals(username))
        .orElse(false);
  }

  public boolean isAdmin(Authentication authentication) {
    if (authentication == null) {
      return false;
    }
    return authentication.getAuthorities().stream()
        .map(GrantedAuthority::getAuthority)
        .anyMatch("ROLE_ADMIN"::equals);
  }
}
