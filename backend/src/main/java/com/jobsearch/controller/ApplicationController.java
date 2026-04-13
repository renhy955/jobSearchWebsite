package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.service.ApplicationService;
import com.jobsearch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/applications")
@RequiredArgsConstructor
@Tag(name = "申请管理", description = "职位申请相关接口")
@SecurityRequirement(name = "Bearer")
public class ApplicationController {
    
    private final ApplicationService applicationService;
    private final UserService userService;
    
    @PostMapping
    @Operation(summary = "申请职位")
    public ResponseEntity<ApiResponse<ApplicationDTO>> apply(@Valid @RequestBody ApplicationCreateRequest request) {
        User user = userService.getAuthenticatedUser();
        ApplicationDTO application = applicationService.apply(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("申请提交成功", application));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "更新申请状态")
    public ResponseEntity<ApiResponse<ApplicationDTO>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        User user = userService.getAuthenticatedUser();
        ApplicationDTO application = applicationService.updateStatus(id, status, user.getId(), notes);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功", application));
    }
    
    @PutMapping("/{id}/withdraw")
    @Operation(summary = "撤回申请")
    public ResponseEntity<ApiResponse<?>> withdraw(@PathVariable Long id) {
        User user = userService.getAuthenticatedUser();
        applicationService.withdraw(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("申请已撤回", null));
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取申请详情")
    public ResponseEntity<ApiResponse<ApplicationDTO>> getById(@PathVariable Long id) {
        ApplicationDTO application = applicationService.getById(id);
        return ResponseEntity.ok(ApiResponse.success(application));
    }
    
    @GetMapping("/my")
    @Operation(summary = "获取我的申请列表")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDTO>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        User user = userService.getAuthenticatedUser();
        PageResponse<ApplicationDTO> applications = applicationService.getByApplicant(user.getId(), page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }
    
    @GetMapping("/job/{jobId}")
    @Operation(summary = "获取职位的申请列表")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDTO>>> getByJob(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ApplicationDTO> applications = applicationService.getByJob(jobId, page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }
    
    @GetMapping("/company/{companyId}")
    @Operation(summary = "获取公司的申请列表")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDTO>>> getByCompany(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ApplicationDTO> applications = applicationService.getByCompany(companyId, page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }
    
    @GetMapping("/check/{jobId}")
    @Operation(summary = "检查是否已申请")
    public ResponseEntity<ApiResponse<Boolean>> hasApplied(@PathVariable Long jobId) {
        User user = userService.getAuthenticatedUser();
        boolean applied = applicationService.hasApplied(jobId, user.getId());
        return ResponseEntity.ok(ApiResponse.success(applied));
    }
}
