package com.jobsearch.controller;

import com.jobsearch.entity.User;
import com.jobsearch.repository.ApplicationRepository;
import com.jobsearch.repository.JobRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台控制器
 * 提供系统统计数据和用户管理功能
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    /**
     * 获取系统统计数据
     * 包括总用户数、活跃职位数、总申请数、雇主数
     *
     * @return 统计数据Map
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("users", userRepository.count());
        stats.put("jobs", jobRepository.countActiveJobs());
        stats.put("applications", applicationRepository.count());
        stats.put("companies", userRepository.countEmployers());
        return ResponseEntity.ok(stats);
    }

    /**
     * 获取所有用户列表
     *
     * @return 用户列表
     */
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}