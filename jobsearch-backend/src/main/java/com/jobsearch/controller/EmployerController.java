package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 雇主控制器
 * 处理雇主相关操作
 */
@RestController
@RequestMapping("/employer")
@RequiredArgsConstructor
public class EmployerController {

    private final EmployerProfileService profileService;
    private final JobService jobService;
    private final JobApplicationService applicationService;
    private final UserService userService;

    /**
     * 获取企业资料
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<EmployerProfileDTO.Response>> getProfile() {
        Long userId = userService.getCurrentUserId();
        EmployerProfileDTO.Response profile = profileService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * 创建/更新企业资料
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<EmployerProfileDTO.Response>> saveProfile(
            @Valid @RequestBody EmployerProfileDTO.Request request) {
        Long userId = userService.getCurrentUserId();
        EmployerProfileDTO.Response profile = profileService.saveProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("保存成功", profile));
    }

    // ==================== 职位管理 ====================

    /**
     * 发布职位
     */
    @PostMapping("/jobs")
    public ResponseEntity<ApiResponse<JobDTO.Response>> createJob(
            @Valid @RequestBody JobDTO.CreateRequest request) {
        Long userId = userService.getCurrentUserId();
        JobDTO.Response job = jobService.createJob(userId, request);
        return ResponseEntity.ok(ApiResponse.success("职位发布成功", job));
    }

    /**
     * 更新职位
     */
    @PutMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<JobDTO.Response>> updateJob(
            @PathVariable Long jobId,
            @Valid @RequestBody JobDTO.UpdateRequest request) {
        Long userId = userService.getCurrentUserId();
        JobDTO.Response job = jobService.updateJob(jobId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("职位更新成功", job));
    }

    /**
     * 删除职位
     */
    @DeleteMapping("/jobs/{jobId}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long jobId) {
        Long userId = userService.getCurrentUserId();
        jobService.deleteJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("职位删除成功", null));
    }

    /**
     * 获取我的职位列表
     */
    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<PageResponse<JobDTO.ListResponse>>> getMyJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = userService.getCurrentUserId();
        PageResponse<JobDTO.ListResponse> jobs = jobService.getEmployerJobs(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    // ==================== 申请管理 ====================

    /**
     * 获取收到的申请列表
     */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<PageResponse<JobApplicationDTO.EmployerResponse>>> getReceivedApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = userService.getCurrentUserId();
        PageResponse<JobApplicationDTO.EmployerResponse> applications =
                applicationService.getEmployerApplications(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    /**
     * 获取指定职位的申请列表
     */
    @GetMapping("/jobs/{jobId}/applications")
    public ResponseEntity<ApiResponse<PageResponse<JobApplicationDTO.EmployerResponse>>> getJobApplications(
            @PathVariable Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = userService.getCurrentUserId();
        PageResponse<JobApplicationDTO.EmployerResponse> applications =
                applicationService.getJobApplications(jobId, userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    /**
     * 更新申请状态
     */
    @PutMapping("/applications/{applicationId}/status")
    public ResponseEntity<ApiResponse<Void>> updateApplicationStatus(
            @PathVariable Long applicationId,
            @Valid @RequestBody JobApplicationDTO.UpdateStatusRequest request) {
        Long userId = userService.getCurrentUserId();
        applicationService.updateApplicationStatus(applicationId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功", null));
    }
}
