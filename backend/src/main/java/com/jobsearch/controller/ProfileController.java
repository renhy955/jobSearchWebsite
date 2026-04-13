package com.jobsearch.controller;

import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.service.JobSeekerProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final JobSeekerProfileService profileService;

    @GetMapping("/user/{userId}")
    public ResponseEntity<JobSeekerProfile> getProfileByUserId(@PathVariable Long userId) {
        return profileService.getProfileByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<JobSeekerProfile> createOrUpdateProfile(@RequestBody JobSeekerProfile profile) {
        return ResponseEntity.ok(profileService.createOrUpdateProfile(profile));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(@PathVariable Long id) {
        profileService.deleteProfile(id);
        return ResponseEntity.ok().build();
    }
}