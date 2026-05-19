package com.example.controller;

import com.example.dto.CreateUserRequest;
import com.example.common.api.ApiResponse;
import com.example.common.api.ApiStatus;
import com.example.dto.DeleteUserResponse;
import com.example.dto.PageResponse;
import com.example.dto.UpdateUserRequest;
import com.example.dto.UserDTO;
import com.example.dto.UserStatsResponse;
import com.example.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.service.UserService;

import java.util.List;

/**
 * 用户控制器 - RESTful API
 */
@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户的增删改查接口")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 创建用户
     * POST /api/users
     */
    @PostMapping
    @Operation(summary = "创建用户", description = "创建一个新用户")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "用户创建成功")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO>> createUser(@Valid @RequestBody CreateUserRequest request,
                                                           HttpServletRequest httpRequest) {
        UserDTO user = userService.createUser(request);
        ApiResponse<UserDTO> response = ApiResponse.success(
                ApiStatus.CREATED, "用户创建成功", user, httpRequest.getRequestURI());
        return new ResponseEntity<>(response, ApiStatus.CREATED.httpStatus());
    }

    /**
     * 获取单个用户
     * GET /api/users/{id}
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查询成功"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @PreAuthorize("@userAccess.canAccessUser(#root.args[0], authentication)")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(
            @Parameter(description = "用户ID", required = true) @PathVariable Long id,
            HttpServletRequest request) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("查询成功", user, request.getRequestURI()));
    }

    /**
     * 获取所有用户
     * GET /api/users
     */
    @GetMapping
    @Operation(summary = "获取所有用户", description = "获取系统中的所有用户列表")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "查询成功")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers(HttpServletRequest request) {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("查询成功", users, request.getRequestURI()));
    }
    /**
     * 分页获取用户
     * GET /api/users/page?page=0&size=10&s
ortBy=createdAt&direction=DESC
     */
    @GetMapping("/page")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> getUsersPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction,
            HttpServletRequest request
    ) {
        Page<UserDTO> users = userService.getUsersPage(page, size, sortBy, direction);
        return ResponseEntity.ok(ApiResponse.success(
                "查询成功",
                PageResponse.from(users),
                request.getRequestURI()));
    }

    /**
     * 根据状态获取用户
     * GET /api/users/status/{status}?page=0&size=10
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> getUsersByStatus(
            @PathVariable User.UserStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request
    ) {
        Page<UserDTO> users = userService.getUsersByStatus(status, page, size);
        return ResponseEntity.ok(ApiResponse.success(
                "查询成功",
                PageResponse.from(users),
                request.getRequestURI()));
    }

    /**
     * 搜索用户（根据用户名或邮箱）
     * GET /api/users/search?keyword=john&page=0&size=10
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request
    ) {
        Page<UserDTO> users = userService.searchUsers(keyword, page, size);
        return ResponseEntity.ok(ApiResponse.success(
                "查询成功",
                PageResponse.from(users),
                request.getRequestURI()));
    }

    /**
     * 更新用户
     * PUT /api/users/{id}
     */
    @PutMapping("/{id}")
    @PreAuthorize("@userAccess.canAccessUser(#root.args[0], authentication)")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request,
            HttpServletRequest httpRequest,
            Authentication authentication
    ) {
        UserDTO user = userService.updateUser(id, request, isAdmin(authentication));
        return ResponseEntity.ok(ApiResponse.success("用户更新成功", user, httpRequest.getRequestURI()));
    }

    /**
     * 删除用户（物理删除）
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DeleteUserResponse>> deleteUser(@PathVariable Long id,
                                                                      HttpServletRequest request) {
        userService.deleteUser(id);
        DeleteUserResponse response = new DeleteUserResponse(id);
        return ResponseEntity.ok(ApiResponse.success("用户删除成功", response, request.getRequestURI()));
    }

    /**
     * 软删除用户
     * POST /api/users/{id}/soft-delete
     */
    @PostMapping("/{id}/soft-delete")
    @PreAuthorize("@userAccess.canAccessUser(#root.args[0], authentication)")
    public ResponseEntity<ApiResponse<UserDTO>> softDeleteUser(@PathVariable Long id,
                                                               HttpServletRequest request) {
        UserDTO user = userService.softDeleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("用户软删除成功", user, request.getRequestURI()));
    }

    /**
     * 获取用户统计信息
     * GET /api/users/stats
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserStatsResponse>> getUserStats(HttpServletRequest request) {
        UserStatsResponse stats = new UserStatsResponse(
                userService.countUsers(),
                userService.countUsersByStatus(User.UserStatus.ACTIVE),
                userService.countUsersByStatus(User.UserStatus.INACTIVE),
                userService.countUsersByStatus(User.UserStatus.SUSPENDED),
                userService.countUsersByStatus(User.UserStatus.DELETED));
        return ResponseEntity.ok(ApiResponse.success("查询成功", stats, request.getRequestURI()));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
