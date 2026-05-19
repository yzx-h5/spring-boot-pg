package com.example.service;

import com.example.dto.UpdateUserRequest;
import com.example.entity.User;
import com.example.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserServiceSecurityTest {

  private final UserRepository userRepository = mock(UserRepository.class);
  private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
  private final UserService userService = new UserService(userRepository, passwordEncoder);

  @Test
  void nonAdminCannotChangeUserStatus() {
    User user = new User();
    user.setId(1L);
    user.setUsername("alice");
    user.setEmail("alice@example.com");
    user.setStatus(User.UserStatus.ACTIVE);

    UpdateUserRequest request = new UpdateUserRequest();
    request.setStatus(User.UserStatus.SUSPENDED);
    when(userRepository.findById(1L)).thenReturn(Optional.of(user));

    assertThrows(AccessDeniedException.class, () -> userService.updateUser(1L, request, false));
  }
}
