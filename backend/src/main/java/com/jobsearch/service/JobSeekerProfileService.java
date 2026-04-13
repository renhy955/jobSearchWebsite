package com.jobsearch.service;

import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.repository.JobSeekerProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class JobSeekerProfileService {

    private final JobSeekerProfileRepository profileRepository;

    public Optional<JobSeekerProfile> getProfileByUserId(Long userId) {
        return profileRepository.findByUserId(userId);
    }

    public JobSeekerProfile createOrUpdateProfile(JobSeekerProfile profile) {
        return profileRepository.findByUserId(profile.getUserId())
                .map(existingProfile -> {
                    existingProfile.setTitle(profile.getTitle());
                    existingProfile.setSummary(profile.getSummary());
                    existingProfile.setExperienceYears(profile.getExperienceYears());
                    existingProfile.setLocation(profile.getLocation());
                    existingProfile.setExpectedSalaryMin(profile.getExpectedSalaryMin());
                    existingProfile.setExpectedSalaryMax(profile.getExpectedSalaryMax());
                    existingProfile.setResumeUrl(profile.getResumeUrl());
                    existingProfile.setSkills(profile.getSkills());
                    return profileRepository.save(existingProfile);
                })
                .orElseGet(() -> profileRepository.save(profile));
    }

    public void deleteProfile(Long id) {
        profileRepository.deleteById(id);
    }
}