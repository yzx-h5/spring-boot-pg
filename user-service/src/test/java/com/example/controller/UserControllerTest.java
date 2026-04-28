package com.example.controller;

import com.example.dto.UserDTO;
import com.example.entity.User;
import com.example.exception.GlobalExceptionHandler;
import com.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class UserControllerTest {

  private final UserService userService = mock(UserService.class);
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    UserController controller = new UserController();
    setField(controller, "userService", userService);
    mockMvc = MockMvcBuilders.standaloneSetup(controller)
        .setControllerAdvice(new GlobalExceptionHandler())
        .build();
  }

  @Test
  void getUserByIdReturnsApiResponse() throws Exception {
    when(userService.getUserById(1L)).thenReturn(buildUserDto(1L, "alice"));

    mockMvc.perform(get("/api/users/1").accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(200))
        .andExpect(jsonPath("$.message").value("查询成功"))
        .andExpect(jsonPath("$.path").value("/api/users/1"))
        .andExpect(jsonPath("$.data.username").value("alice"));
  }

  @Test
  void getUsersPageReturnsUnifiedPageStructure() throws Exception {
    PageImpl<UserDTO> page = new PageImpl<>(
        List.of(buildUserDto(1L, "alice")),
        PageRequest.of(0, 10),
        1);
    when(userService.getUsersPage(0, 10, "createdAt", "DESC")).thenReturn(page);

    mockMvc.perform(get("/api/users/page")
            .param("page", "0")
            .param("size", "10")
            .param("sortBy", "createdAt")
            .param("direction", "DESC")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.statusCode").value(200))
        .andExpect(jsonPath("$.data.items[0].username").value("alice"))
        .andExpect(jsonPath("$.data.page").value(0))
        .andExpect(jsonPath("$.data.size").value(10))
        .andExpect(jsonPath("$.data.totalElements").value(1))
        .andExpect(jsonPath("$.data.totalPages").value(1));
  }

  private UserDTO buildUserDto(Long id, String username) {
    User user = new User();
    user.setId(id);
    user.setUsername(username);
    user.setEmail(username + "@example.com");
    user.setStatus(User.UserStatus.ACTIVE);
    user.setCreatedAt(LocalDateTime.now());
    user.setUpdatedAt(LocalDateTime.now());
    return new UserDTO(user);
  }
}
