package com.jobsearch.controller;

import com.jobsearch.dto.ApiResponse;
import com.jobsearch.dto.JobApplicationDTO;
import com.jobsearch.dto.JobSeekerProfileDTO;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.service.JobApplicationService;
import com.jobsearch.service.JobSeekerProfileService;
import com.jobsearch.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 求职者控制器
 * 处理求职者相关操作
 */
@RestController
@RequestMapping("/job-seeker")
@RequiredArgsConstructor
public class JobSeekerController {

    private final JobSeekerProfileService profileService;
    private final JobApplicationService applicationService;
    private final UserService userService;

    /**
     * 获取个人资料
     */
    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<JobSeekerProfileDTO.Response>> getProfile() {
        Long userId = userService.getCurrentUserId();
        JobSeekerProfileDTO.Response profile = profileService.getProfile(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    /**
     * 创建/更新个人资料
     */
    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<JobSeekerProfileDTO.Response>> saveProfile(
            @Valid @RequestBody JobSeekerProfileDTO.Request request) {
        Long userId = userService.getCurrentUserId();
        JobSeekerProfileDTO.Response profile = profileService.saveProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("保存成功", profile));
    }

    /**
     * 提交职位申请
     */
    @PostMapping("/applications")
    public ResponseEntity<ApiResponse<JobApplicationDTO.Response>> applyJob(
            @Valid @RequestBody JobApplicationDTO.CreateRequest request) {
        Long userId = userService.getCurrentUserId();
        JobApplicationDTO.Response application = applicationService.applyJob(userId, request);
        return ResponseEntity.ok(ApiResponse.success("申请提交成功", application));
    }

    /**
     * 获取我的申请列表
     */
    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<PageResponse<JobApplicationDTO.JobSeekerResponse>>> getMyApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = userService.getCurrentUserId();
        PageResponse<JobApplicationDTO.JobSeekerResponse> applications =
                applicationService.getApplicantApplications(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    /**
     * 撤回申请
     */
    @PutMapping("/applications/{applicationId}/withdraw")
    public ResponseEntity<ApiResponse<Void>> withdrawApplication(@PathVariable Long applicationId) {
        Long userId = userService.getCurrentUserId();
        applicationService.withdrawApplication(applicationId, userId);
        return ResponseEntity.ok(ApiResponse.success("申请已撤回", null));
    }
}
