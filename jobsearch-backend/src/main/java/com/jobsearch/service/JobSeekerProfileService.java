package com.jobsearch.service;

import com.jobsearch.dto.JobSeekerProfileDTO;
import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobSeekerProfileRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 求职者资料服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobSeekerProfileService {

    private final JobSeekerProfileRepository profileRepository;
    private final UserRepository userRepository;

    /**
     * 获取求职者资料
     */
    public JobSeekerProfileDTO.Response getProfile(Long userId) {
        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElse(null);

        if (profile == null) {
            return null;
        }

        return convertToResponse(profile);
    }

    /**
     * 创建或更新求职者资料
     */
    @Transactional
    public JobSeekerProfileDTO.Response saveProfile(Long userId, JobSeekerProfileDTO.Request request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        JobSeekerProfile profile = profileRepository.findByUserId(userId)
                .orElse(null);

        if (profile == null) {
            profile = new JobSeekerProfile();
            profile.setUser(user);
        }

        // 更新字段
        if (request.getGender() != null) profile.setGender(request.getGender());
        if (request.getBirthDate() != null) profile.setBirthDate(request.getBirthDate());
        if (request.getLocation() != null) profile.setLocation(request.getLocation());
        if (request.getEducation() != null) profile.setEducation(request.getEducation());
        if (request.getSchool() != null) profile.setSchool(request.getSchool());
        if (request.getMajor() != null) profile.setMajor(request.getMajor());
        if (request.getGraduationYear() != null) profile.setGraduationYear(request.getGraduationYear());
        if (request.getWorkExperience() != null) profile.setWorkExperience(request.getWorkExperience());
        if (request.getSkills() != null) profile.setSkills(request.getSkills());
        if (request.getSelfIntroduction() != null) profile.setSelfIntroduction(request.getSelfIntroduction());
        if (request.getResumeUrl() != null) profile.setResumeUrl(request.getResumeUrl());
        if (request.getExpectedPosition() != null) profile.setExpectedPosition(request.getExpectedPosition());
        if (request.getExpectedSalary() != null) profile.setExpectedSalary(request.getExpectedSalary());
        if (request.getExpectedLocation() != null) profile.setExpectedLocation(request.getExpectedLocation());

        JobSeekerProfile savedProfile = profileRepository.save(profile);
        log.info("求职者资料保存成功: userId={}", userId);

        return convertToResponse(savedProfile);
    }

    /**
     * 转换为Response DTO
     */
    private JobSeekerProfileDTO.Response convertToResponse(JobSeekerProfile profile) {
        return JobSeekerProfileDTO.Response.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .gender(profile.getGender())
                .birthDate(profile.getBirthDate())
                .location(profile.getLocation())
                .education(profile.getEducation())
                .school(profile.getSchool())
                .major(profile.getMajor())
                .graduationYear(profile.getGraduationYear())
                .workExperience(profile.getWorkExperience())
                .skills(profile.getSkills())
                .selfIntroduction(profile.getSelfIntroduction())
                .resumeUrl(profile.getResumeUrl())
                .expectedPosition(profile.getExpectedPosition())
                .expectedSalary(profile.getExpectedSalary())
                .expectedLocation(profile.getExpectedLocation())
                .createdAt(profile.getCreatedAt())
                .updatedAt(profile.getUpdatedAt())
                .build();
    }
}
