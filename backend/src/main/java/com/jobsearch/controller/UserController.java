package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户信息相关接口")
@SecurityRequirement(name = "Bearer")
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/me")
    @Operation(summary = "获取当前用户信息")
    public ResponseEntity<ApiResponse<UserDTO>> getCurrentUser() {
        UserDTO user = userService.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @PutMapping("/me")
    @Operation(summary = "更新个人资料")
    public ResponseEntity<ApiResponse<UserDTO>> updateProfile(@Valid @RequestBody UserUpdateRequest request) {
        UserDTO user = userService.updateProfile(request);
        return ResponseEntity.ok(ApiResponse.success("资料更新成功", user));
    }
    
    @PutMapping("/me/skills")
    @Operation(summary = "更新用户技能")
    public ResponseEntity<ApiResponse<UserDTO>> updateSkills(@RequestBody Set<Long> skillIds) {
        UserDTO user = userService.updateSkills(skillIds);
        return ResponseEntity.ok(ApiResponse.success("技能更新成功", user));
    }
    
    @PutMapping("/me/password")
    @Operation(summary = "修改密码")
    public ResponseEntity<ApiResponse<?>> changePassword(@RequestBody Map<String, String> request) {
        userService.changePassword(request.get("oldPassword"), request.get("newPassword"));
        return ResponseEntity.ok(ApiResponse.success("密码修改成功", null));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取用户公开信息")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user));
    }
    
    @GetMapping
    @Operation(summary = "获取用户列表（管理员）")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<UserDTO> users = userService.getAllUsers(
                PageRequest.of(page, size, Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @GetMapping("/role/{role}")
    @Operation(summary = "按角色获取用户")
    public ResponseEntity<ApiResponse<java.util.List<UserDTO>>> getUsersByRole(@PathVariable String role) {
        java.util.List<UserDTO> users = userService.getUsersByRole(role);
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "更新用户状态（管理员）")
    public ResponseEntity<ApiResponse<?>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功", null));
    }
}
