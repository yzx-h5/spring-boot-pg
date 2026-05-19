package com.example.service;

import com.example.dto.CreateUserRequest;
import com.example.dto.UpdateUserRequest;
import com.example.dto.UserDTO;
import com.example.entity.User;
import com.example.exception.ResourceNotFoundException;
import com.example.exception.DuplicateResourceException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务层
 */
@Service
@Transactional(readOnly = true)
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  /**
   * 创建用户
   */
  @Transactional
  public UserDTO createUser(CreateUserRequest request) {
    // 检查用户名是否已存在
    if (userRepository.existsByUsername(request.getUsername())) {
      throw new DuplicateResourceException("用户名已存在: " + request.getUsername());
    }

    // 检查邮箱是否已存在
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new DuplicateResourceException("邮箱已存在: " + request.getEmail());
    }

    // 创建用户实体
    User user = new User();
    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setFirstName(request.getFirstName());
    user.setLastName(request.getLastName());
    user.setPhone(request.getPhone());
    user.setStatus(User.UserStatus.ACTIVE);
    user.setRole(User.UserRole.USER);

    // 保存到数据库
    User savedUser = userRepository.save(user);

    return new UserDTO(savedUser);
  }

  /**
   * 根据 ID 获取用户
   */
  public UserDTO getUserById(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("用户不存在,ID: " + id));
    return new UserDTO(user);
  }

  /**
   * 根据用户名获取用户
   */
  public UserDTO getUserByUsername(String username) {
    User user = userRepository.findByUsername(username)
        .orElseThrow(() -> new ResourceNotFoundException("用户不存在,用户名: " + username));
    return new UserDTO(user);
  }

  /**
   * 获取所有用户
   */
  public List<UserDTO> getAllUsers() {
    return userRepository.findAll().stream()
        .map(UserDTO::new)
        .collect(Collectors.toList());
  }

  /**
   * 分页获取用户
   */
  public Page<UserDTO> getUsersPage(int page, int size, String sortBy, String direction) {
    Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
    Pageable pageable = PageRequest.of(page, size, sort);
    return userRepository.findAll(pageable).map(UserDTO::new);
  }

  /**
   * 根据状态获取用户（分页）
   */
  public Page<UserDTO> getUsersByStatus(User.UserStatus status, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return userRepository.findByStatus(status, pageable).map(UserDTO::new);
  }

  /**
   * 搜索用户（根据用户名或邮箱模糊查询）
   */
  public Page<UserDTO> searchUsers(String keyword, int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        keyword, keyword, pageable).map(UserDTO::new);
  }

  /**
   * 更新用户
   */
  @Transactional
  public UserDTO updateUser(Long id, UpdateUserRequest request, boolean allowStatusChange) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("用户不存在,ID: " + id));

    // 更新邮箱（检查是否重复）
    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
      if (userRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateResourceException("邮箱已存在: " + request.getEmail());
      }
      user.setEmail(request.getEmail());
    }

    // 更新其他字段
    if (request.getFirstName() != null) {
      user.setFirstName(request.getFirstName());
    }
    if (request.getLastName() != null) {
      user.setLastName(request.getLastName());
    }
    if (request.getPhone() != null) {
      user.setPhone(request.getPhone());
    }
    if (request.getStatus() != null && !allowStatusChange) {
      throw new AccessDeniedException("只有管理员可以修改用户状态");
    }
    if (request.getStatus() != null) {
      user.setStatus(request.getStatus());
    }

    User updatedUser = userRepository.save(user);
    return new UserDTO(updatedUser);
  }

  /**
   * 删除用户（物理删除）
   */
  @Transactional
  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new ResourceNotFoundException("用户不存在,ID: " + id);
    }
    userRepository.deleteById(id);
  }

  /**
   * 软删除用户（标记为已删除状态）
   */
  @Transactional
  public UserDTO softDeleteUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("用户不存在,ID: " + id));

    user.setStatus(User.UserStatus.DELETED);
    User updatedUser = userRepository.save(user);
    return new UserDTO(updatedUser);
  }

  /**
   * 统计用户总数
   */
  public long countUsers() {
    return userRepository.count();
  }

  /**
   * 统计指定状态的用户数量
   */
  public long countUsersByStatus(User.UserStatus status) {
    return userRepository.findByStatus(status).size();
  }
}
