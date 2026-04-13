package com.jobsearch.controller;

import com.jobsearch.dto.*;
import com.jobsearch.service.SavedJobService;
import com.jobsearch.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/saved-jobs")
@RequiredArgsConstructor
@Tag(name = "收藏管理", description = "职位收藏相关接口")
@SecurityRequirement(name = "Bearer")
public class SavedJobController {
    
    private final SavedJobService savedJobService;
    private final UserService userService;
    
    @PostMapping("/{jobId}")
    @Operation(summary = "收藏职位")
    public ResponseEntity<ApiResponse<?>> saveJob(@PathVariable Long jobId) {
        Long userId = userService.getAuthenticatedUser().getId();
        savedJobService.saveJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("收藏成功", null));
    }
    
    @DeleteMapping("/{jobId}")
    @Operation(summary = "取消收藏")
    public ResponseEntity<ApiResponse<?>> unsaveJob(@PathVariable Long jobId) {
        Long userId = userService.getAuthenticatedUser().getId();
        savedJobService.unsaveJob(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success("已取消收藏", null));
    }
    
    @GetMapping("/check/{jobId}")
    @Operation(summary = "检查是否已收藏")
    public ResponseEntity<ApiResponse<Boolean>> isSaved(@PathVariable Long jobId) {
        Long userId = userService.getAuthenticatedUser().getId();
        boolean saved = savedJobService.isSaved(jobId, userId);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }
    
    @GetMapping
    @Operation(summary = "获取收藏列表")
    public ResponseEntity<ApiResponse<PageResponse<JobDTO>>> getSavedJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = userService.getAuthenticatedUser().getId();
        PageResponse<JobDTO> jobs = savedJobService.getSavedJobs(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }
}
