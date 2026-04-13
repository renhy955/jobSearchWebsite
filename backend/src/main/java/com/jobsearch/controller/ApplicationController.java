package com.jobsearch.controller;

import com.jobsearch.entity.Application;
import com.jobsearch.service.ApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Application> applyForJob(@RequestBody Application application) {
        return ResponseEntity.ok(applicationService.applyForJob(application));
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('JOB_SEEKER')")
    public ResponseEntity<Page<Application>> getUserApplications(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(applicationService.getUserApplications(userId, page, size));
    }

    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYER')")
    public ResponseEntity<List<Application>> getJobApplications(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getJobApplications(jobId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Application> getApplicationById(@PathVariable Long id) {
        return applicationService.getApplicationById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYER')")
    public ResponseEntity<Application> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam Application.ApplicationStatus status
    ) {
        return ResponseEntity.ok(applicationService.updateApplicationStatus(id, status));
    }

    @GetMapping("/check/{jobId}/{userId}")
    public ResponseEntity<Boolean> hasUserApplied(
            @PathVariable Long jobId,
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(applicationService.hasUserApplied(jobId, userId));
    }

    @GetMapping("/count/{jobId}")
    public ResponseEntity<Long> getApplicationCountForJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicationCountForJob(jobId));
    }
}