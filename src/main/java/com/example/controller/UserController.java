package com.example.controller;

import com.example.dto.CreateUserRequest;
import com.example.dto.UpdateUserRequest;
import com.example.dto.UserDTO;
import com.example.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.service.UserService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器 - RESTful API
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户的增删改查接口")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 创建用户
     * POST /api/users
     */
    @PostMapping
    @Operation(summary = "创建用户", description = "创建一个新用户")
    @ApiResponse(responseCode = "201", description = "用户创建成功")
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserDTO user = userService.createUser(request);
        return new ResponseEntity<>(user, HttpStatus.CREATED);
    }

    /**
     * 获取单个用户
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    public ResponseEntity<UserDTO> getUserById(
            @Parameter(description = "用户ID", required = true) @PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * 获取所有用户
     * GET /api/users
     */
    @GetMapping
    @Operation(summary = "获取所有用户", description = "获取系统中的所有用户列表")
    @ApiResponse(responseCode = "200", description = "查询成功")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    /**
     * 分页获取用户
     * GET /api/users/page?page=0&size=10&s
ortBy=createdAt&direction=DESC
     */
    @GetMapping("/page")
    public ResponseEntity<Page<UserDTO>> getUsersPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        Page<UserDTO> users = userService.getUsersPage(page, size, sortBy, direction);
        return ResponseEntity.ok(users);
    }

    /**
     * 根据状态获取用户
     * GET /api/users/status/{status}?page=0&size=10
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<UserDTO>> getUsersByStatus(
            @PathVariable User.UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<UserDTO> users = userService.getUsersByStatus(status, page, size);
        return ResponseEntity.ok(users);
    }

    /**
     * 搜索用户（根据用户名或邮箱）
     * GET /api/users/search?keyword=john&page=0&size=10
     */
    @GetMapping("/search")
    public ResponseEntity<Page<UserDTO>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<UserDTO> users = userService.searchUsers(keyword, page, size);
        return ResponseEntity.ok(users);
    }

    /**
     * 更新用户
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        UserDTO user = userService.updateUser(id, request);
        return ResponseEntity.ok(user);
    }

    /**
     * 删除用户（物理删除）
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "用户删除成功");
        response.put("id", id.toString());
        return ResponseEntity.ok(response);
    }

    /**
     * 软删除用户
     * POST /api/users/{id}/soft-delete
     */
    @PostMapping("/{id}/soft-delete")
    public ResponseEntity<UserDTO> softDeleteUser(@PathVariable Long id) {
        UserDTO user = userService.softDeleteUser(id);
        return ResponseEntity.ok(user);
    }

    /**
     * 获取用户统计信息
     * GET /api/users/stats
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userService.countUsers());
        stats.put("activeUsers", userService.countUsersByStatus(User.UserStatus.ACTIVE));
        stats.put("inactiveUsers", userService.countUsersByStatus(User.UserStatus.INACTIVE));
        stats.put("suspendedUsers", userService.countUsersByStatus(User.UserStatus.SUSPENDED));
        stats.put("deletedUsers", userService.countUsersByStatus(User.UserStatus.DELETED));
        return ResponseEntity.ok(stats);
    }
}

