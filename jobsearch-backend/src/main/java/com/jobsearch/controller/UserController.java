package com.jobsearch.controller;

import com.jobsearch.dto.ApiResponse;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.dto.UserDTO;
import com.jobsearch.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 处理用户信息管理相关请求
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO.UserInfo>> getCurrentUser() {
        Long userId = userService.getCurrentUserId();
        UserDTO.UserInfo userInfo = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(userInfo));
    }

    /**
     * 更新当前用户信息
     */
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserDTO.UserInfo>> updateCurrentUser(
            @Valid @RequestBody UserDTO.UpdateRequest request) {
        Long userId = userService.getCurrentUserId();
        UserDTO.UserInfo userInfo = userService.updateUser(userId, request);
        return ResponseEntity.ok(ApiResponse.success("更新成功", userInfo));
    }

    /**
     * 修改密码
     */
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @Valid @RequestBody UserDTO.ChangePasswordRequest request) {
        Long userId = userService.getCurrentUserId();
        userService.changePassword(userId, request);
        return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
    }

    /**
     * 获取用户列表（管理员）
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO.UserInfo>>> getUserList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        PageResponse<UserDTO.UserInfo> users = userService.getUserList(page, size, keyword);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * 获取指定用户信息（管理员）
     */
    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<UserDTO.UserInfo>> getUserById(@PathVariable Long userId) {
        UserDTO.UserInfo userInfo = userService.getUserById(userId);
        return ResponseEntity.ok(ApiResponse.success(userInfo));
    }

    /**
     * 更新用户状态（管理员）
     */
    @PutMapping("/{userId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> updateUserStatus(
            @PathVariable Long userId,
            @RequestParam String status) {
        userService.updateUserStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功", null));
    }

    /**
     * 删除用户（管理员）
     */
    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.ok(ApiResponse.success("删除成功", null));
    }
}
