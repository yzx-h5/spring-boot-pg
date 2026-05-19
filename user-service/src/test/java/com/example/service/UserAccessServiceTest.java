package com.example.service;

import com.example.entity.User;
import com.example.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserAccessServiceTest {

  private final UserRepository userRepository = mock(UserRepository.class);
  private final UserAccessService userAccessService = new UserAccessService(userRepository);

  @Test
  void allowsOwnerToAccessOwnUserRecord() {
    User user = new User();
    user.setUsername("alice");
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
        "alice", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));

    assertTrue(userAccessService.canAccessUser(1L, authentication));
  }

  @Test
  void deniesUserAccessToAnotherUserRecord() {
    User user = new User();
    user.setUsername("bob");
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
        "alice", "n/a", List.of(new SimpleGrantedAuthority("ROLE_USER")));

    assertFalse(userAccessService.canAccessUser(1L, authentication));
  }

  @Test
  void allowsAdminToAccessAnyUserRecord() {
    UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
        "admin", "n/a", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

    assertTrue(userAccessService.canAccessUser(1L, authentication));
  }
}
