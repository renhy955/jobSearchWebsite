package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.service.JobService;
import com.jobsearch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
@Tag(name = "职位管理", description = "职位相关接口")
public class JobController {
    
    private final JobService jobService;
    private final UserService userService;
    
    @PostMapping
    @Operation(summary = "创建职位", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<JobDTO>> createJob(@Valid @RequestBody JobCreateRequest request) {
        User user = userService.getAuthenticatedUser();
        JobDTO job = jobService.createJob(request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("职位发布成功", job));
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新职位", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<JobDTO>> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobCreateRequest request) {
        User user = userService.getAuthenticatedUser();
        JobDTO job = jobService.updateJob(id, request, user.getId());
        return ResponseEntity.ok(ApiResponse.success("职位更新成功", job));
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除职位", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<?>> deleteJob(@PathVariable Long id) {
        User user = userService.getAuthenticatedUser();
        jobService.deleteJob(id, user.getId());
        return ResponseEntity.ok(ApiResponse.success("职位已删除", null));
    }
    
    @GetMapping("/public/{id}")
    @Operation(summary = "获取职位详情")
    public ResponseEntity<ApiResponse<JobDTO>> getJobById(@PathVariable Long id) {
        JobDTO job = jobService.getJobById(id);
        return ResponseEntity.ok(ApiResponse.success(job));
    }
    
    @PostMapping("/public/search")
    @Operation(summary = "搜索职位")
    public ResponseEntity<ApiResponse<PageResponse<JobDTO>>> searchJobs(@RequestBody JobSearchRequest request) {
        PageResponse<JobDTO> jobs = jobService.searchJobs(request);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
    
    @GetMapping("/public/featured")
    @Operation(summary = "获取推荐职位")
    public ResponseEntity<ApiResponse<List<JobDTO>>> getFeaturedJobs() {
        List<JobDTO> jobs = jobService.getFeaturedJobs();
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
    
    @GetMapping("/public/urgent")
    @Operation(summary = "获取急聘职位")
    public ResponseEntity<ApiResponse<List<JobDTO>>> getUrgentJobs() {
        List<JobDTO> jobs = jobService.getUrgentJobs();
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
    
    @GetMapping("/company/{companyId}")
    @Operation(summary = "获取公司职位列表", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<PageResponse<JobDTO>>> getJobsByCompany(
            @PathVariable Long companyId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<JobDTO> jobs = jobService.getJobsByCompany(companyId, page, size);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
    
    @GetMapping("/public/locations")
    @Operation(summary = "获取所有工作地点")
    public ResponseEntity<ApiResponse<List<String>>> getAllLocations() {
        List<String> locations = jobService.getAllLocations();
        return ResponseEntity.ok(ApiResponse.success(locations));
    }
    
    @GetMapping("/public/types")
    @Operation(summary = "获取所有工作类型")
    public ResponseEntity<ApiResponse<List<String>>> getAllJobTypes() {
        List<String> types = jobService.getAllJobTypes();
        return ResponseEntity.ok(ApiResponse.success(types));
    }
    
    @GetMapping("/public/experience-levels")
    @Operation(summary = "获取所有经验要求")
    public ResponseEntity<ApiResponse<List<String>>> getAllExperienceLevels() {
        List<String> levels = jobService.getAllExperienceLevels();
        return ResponseEntity.ok(ApiResponse.success(levels));
    }
    
    @PutMapping("/{id}/status")
    @Operation(summary = "更新职位状态（管理员）", security = @SecurityRequirement(name = "Bearer"))
    public ResponseEntity<ApiResponse<?>> updateJobStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        jobService.updateJobStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功", null));
    }
}
