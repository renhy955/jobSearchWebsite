package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "管理员接口", description = "管理员专用接口")
@SecurityRequirement(name = "Bearer")
public class AdminController {
    
    private final UserService userService;
    private final JobService jobService;
    private final CompanyService companyService;
    private final ApplicationService applicationService;
    
    @GetMapping("/dashboard")
    @Operation(summary = "获取仪表盘统计数据")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/users")
    @Operation(summary = "获取所有用户")
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<UserDTO> users = userService.getAllUsers(
                org.springframework.data.domain.PageRequest.of(page, size,
                        org.springframework.data.domain.Sort.by("createdAt").descending()));
        return ResponseEntity.ok(ApiResponse.success(users));
    }
    
    @PutMapping("/users/{id}/status")
    @Operation(summary = "更新用户状态")
    public ResponseEntity<ApiResponse<?>> updateUserStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        userService.updateUserStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("用户状态已更新", null));
    }
    
    @PutMapping("/jobs/{id}/status")
    @Operation(summary = "更新职位状态")
    public ResponseEntity<ApiResponse<?>> updateJobStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        jobService.updateJobStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("职位状态已更新", null));
    }
    
    @PutMapping("/companies/{id}/verify")
    @Operation(summary = "认证公司")
    public ResponseEntity<ApiResponse<?>> verifyCompany(@PathVariable Long id) {
        companyService.verifyCompany(id);
        return ResponseEntity.ok(ApiResponse.success("公司已认证", null));
    }
}
