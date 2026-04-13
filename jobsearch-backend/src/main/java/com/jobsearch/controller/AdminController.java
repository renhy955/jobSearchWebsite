package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.entity.EmployerProfile;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.JobApplication;
import com.jobsearch.entity.User;
import com.jobsearch.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 管理员控制器
 * 处理系统管理相关请求
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private JobService jobService;

    @Autowired
    private JobApplicationService applicationService;

    @Autowired
    private EmployerProfileService companyProfileService;

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 用户统计
        stats.put("totalUsers", userService.countUsers());
        stats.put("todayNewUsers", userService.countTodayNewUsers());
        
        // 职位统计
        stats.put("totalJobs", jobService.countJobs());
        stats.put("todayNewJobs", jobService.countTodayNewJobs());
        
        // 申请统计
        stats.put("totalApplications", applicationService.countApplications());
        stats.put("todayNewApplications", applicationService.countTodayNewApplications());
        
        // 待审核企业
        stats.put("pendingVerifications", companyProfileService.countPendingVerifications());
        
        // 用户分布
        Map<String, Long> roleDistribution = userService.getRoleDistribution();
        long total = roleDistribution.values().stream().mapToLong(Long::longValue).sum();
        if (total > 0) {
            stats.put("jobSeekerPercent", (int) (roleDistribution.getOrDefault("JOB_SEEKER", 0L) * 100 / total));
            stats.put("employerPercent", (int) (roleDistribution.getOrDefault("EMPLOYER", 0L) * 100 / total));
            stats.put("adminPercent", (int) (roleDistribution.getOrDefault("ADMIN", 0L) * 100 / total));
        }
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Page<User>>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<User> users = userService.findAllForAdmin(page, size, role, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    @PostMapping("/users")
    public ResponseEntity<ApiResponse<User>> createUser(@RequestBody User user) {
        User createdUser = userService.createByAdmin(user);
        return ResponseEntity.ok(ApiResponse.success("创建成功", createdUser));
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updatedUser = userService.updateByAdmin(id, user);
        return ResponseEntity.ok(ApiResponse.success("更新成功", updatedUser));
    }

    @PostMapping("/users/{id}/toggle-status")
    public ResponseEntity<ApiResponse<Void>> toggleUserStatus(@PathVariable Long id) {
        userService.toggleStatus(id);
        return ResponseEntity.ok(ApiResponse.<Void>success("操作成功", null));
    }

    // ==================== 职位管理 ====================

    @GetMapping("/jobs")
    public ResponseEntity<ApiResponse<Page<Job>>> getAllJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<Job> jobs = jobService.findAllForAdmin(page, size, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    @DeleteMapping("/jobs/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobService.deleteByAdmin(id);
        return ResponseEntity.ok(ApiResponse.<Void>success("删除成功", null));
    }

    // ==================== 企业管理 ====================

    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<Page<EmployerProfile>>> getCompanies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<EmployerProfile> companies = companyProfileService.findAllForAdmin(page, size, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    @PostMapping("/companies/{id}/verify")
    public ResponseEntity<ApiResponse<Void>> verifyCompany(
            @PathVariable Long id,
            @RequestParam String status) {
        companyProfileService.verifyByAdmin(id, status);
        return ResponseEntity.ok(ApiResponse.<Void>success("审核完成", null));
    }

    // ==================== 申请管理 ====================

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<Page<JobApplication>>> getAllApplications(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        Page<JobApplication> applications = applicationService.findAllForAdmin(page, size, status, keyword);
        return ResponseEntity.ok(ApiResponse.success(applications));
    }

    // ==================== 系统设置 ====================

    @GetMapping("/settings")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSettings() {
        // 实际项目中应从数据库或配置文件读取
        Map<String, Object> settings = new HashMap<>();
        settings.put("siteName", "求职招聘网");
        settings.put("allowRegistration", true);
        settings.put("requireCompanyVerification", true);
        settings.put("requireJobApproval", false);
        settings.put("dailyApplyLimit", 10);
        return ResponseEntity.ok(ApiResponse.success(settings));
    }

    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<Void>> updateSettings(@RequestBody Map<String, Object> settings) {
        // 实际项目中应保存到数据库或配置文件
        return ResponseEntity.ok(ApiResponse.<Void>success("保存成功", null));
    }
}
