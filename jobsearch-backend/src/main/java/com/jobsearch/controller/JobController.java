package com.jobsearch.controller;

import com.jobsearch.dto.ApiResponse;
import com.jobsearch.dto.EmployerProfileDTO;
import com.jobsearch.dto.JobDTO;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.service.EmployerProfileService;
import com.jobsearch.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 职位公开接口控制器
 * 处理职位搜索、浏览等公开请求
 */
@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final EmployerProfileService employerProfileService;

    /**
     * 搜索职位
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<JobDTO.ListResponse>>> searchJobs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String industry,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) String experience,
            @RequestParam(required = false) String education,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        JobDTO.SearchRequest request = JobDTO.SearchRequest.builder()
                .keyword(keyword)
                .location(location)
                .industry(industry)
                .jobType(jobType)
                .experience(experience)
                .education(education)
                .build();

        PageResponse<JobDTO.ListResponse> jobs = jobService.searchJobs(request, page, size);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    /**
     * 获取职位详情
     */
    @GetMapping("/{jobId}")
    public ResponseEntity<ApiResponse<JobDTO.Response>> getJobDetail(@PathVariable Long jobId) {
        JobDTO.Response job = jobService.getJobDetail(jobId);
        return ResponseEntity.ok(ApiResponse.success(job));
    }

    /**
     * 获取最新职位
     */
    @GetMapping("/latest")
    public ResponseEntity<ApiResponse<List<JobDTO.ListResponse>>> getLatestJobs(
            @RequestParam(defaultValue = "10") int limit) {
        List<JobDTO.ListResponse> jobs = jobService.getLatestJobs(limit);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    /**
     * 获取热门职位
     */
    @GetMapping("/hot")
    public ResponseEntity<ApiResponse<List<JobDTO.ListResponse>>> getHotJobs(
            @RequestParam(defaultValue = "10") int limit) {
        List<JobDTO.ListResponse> jobs = jobService.getHotJobs(limit);
        return ResponseEntity.ok(ApiResponse.success(jobs));
    }

    // ==================== 企业公开接口 ====================

    /**
     * 获取企业列表
     */
    @GetMapping("/companies")
    public ResponseEntity<ApiResponse<PageResponse<EmployerProfileDTO.Response>>> getCompanyList(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        PageResponse<EmployerProfileDTO.Response> companies = employerProfileService.getCompanyList(page, size, keyword);
        return ResponseEntity.ok(ApiResponse.success(companies));
    }

    /**
     * 获取企业详情
     */
    @GetMapping("/companies/{companyId}")
    public ResponseEntity<ApiResponse<EmployerProfileDTO.Response>> getCompanyDetail(@PathVariable Long companyId) {
        EmployerProfileDTO.Response company = employerProfileService.getCompanyDetail(companyId);
        return ResponseEntity.ok(ApiResponse.success(company));
    }
}
