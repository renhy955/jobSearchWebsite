package com.jobsearch.service;

import com.jobsearch.dto.JobApplicationDTO;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.JobApplication;
import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobApplicationRepository;
import com.jobsearch.repository.JobRepository;
import com.jobsearch.repository.JobSeekerProfileRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 职位申请服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    private final JobSeekerProfileRepository profileRepository;

    /**
     * 提交职位申请
     */
    @Transactional
    public JobApplicationDTO.Response applyJob(Long applicantId, JobApplicationDTO.CreateRequest request) {
        // 检查职位是否存在且有效
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (job.getStatus() != Job.JobStatus.ACTIVE) {
            throw new RuntimeException("该职位已停止招聘");
        }

        // 检查是否已申请
        if (applicationRepository.existsByApplicantIdAndJobId(applicantId, request.getJobId())) {
            throw new RuntimeException("您已申请过该职位");
        }

        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 创建申请
        JobApplication application = JobApplication.builder()
                .job(job)
                .applicant(applicant)
                .resumeUrl(request.getResumeUrl())
                .coverLetter(request.getCoverLetter())
                .status(JobApplication.ApplicationStatus.PENDING)
                .build();

        JobApplication savedApplication = applicationRepository.save(application);

        // 更新职位申请数
        job.setApplyCount(job.getApplyCount() + 1);
        jobRepository.save(job);

        log.info("职位申请提交成功: applicationId={}, jobId={}, applicantId={}",
                savedApplication.getId(), request.getJobId(), applicantId);

        return convertToResponse(savedApplication);
    }

    /**
     * 获取求职者的申请列表
     */
    public PageResponse<JobApplicationDTO.JobSeekerResponse> getApplicantApplications(Long applicantId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<JobApplication> applicationPage = applicationRepository.findByApplicantId(applicantId, pageable);

        return PageResponse.of(
                applicationPage.getContent().stream()
                        .map(this::convertToJobSeekerResponse)
                        .toList(),
                applicationPage.getNumber(),
                applicationPage.getSize(),
                applicationPage.getTotalElements()
        );
    }

    /**
     * 获取雇主的申请列表
     */
    public PageResponse<JobApplicationDTO.EmployerResponse> getEmployerApplications(Long employerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<JobApplication> applicationPage = applicationRepository.findByEmployerId(employerId, pageable);

        return PageResponse.of(
                applicationPage.getContent().stream()
                        .map(this::convertToEmployerResponse)
                        .toList(),
                applicationPage.getNumber(),
                applicationPage.getSize(),
                applicationPage.getTotalElements()
        );
    }

    /**
     * 获取职位的申请列表
     */
    public PageResponse<JobApplicationDTO.EmployerResponse> getJobApplications(Long jobId, Long employerId, int page, int size) {
        // 验证职位归属
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (!job.getEmployer().getId().equals(employerId)) {
            throw new RuntimeException("无权查看此职位的申请");
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<JobApplication> applicationPage = applicationRepository.findByJobId(jobId, pageable);

        return PageResponse.of(
                applicationPage.getContent().stream()
                        .map(this::convertToEmployerResponse)
                        .toList(),
                applicationPage.getNumber(),
                applicationPage.getSize(),
                applicationPage.getTotalElements()
        );
    }

    /**
     * 更新申请状态（雇主）
     */
    @Transactional
    public void updateApplicationStatus(Long applicationId, Long employerId, JobApplicationDTO.UpdateStatusRequest request) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        // 验证是否是该雇主的职位
        if (!application.getJob().getEmployer().getId().equals(employerId)) {
            throw new RuntimeException("无权处理此申请");
        }

        application.setStatus(JobApplication.ApplicationStatus.valueOf(request.getStatus()));
        application.setEmployerFeedback(request.getEmployerFeedback());
        application.setProcessedAt(LocalDateTime.now());

        applicationRepository.save(application);
        log.info("申请状态更新成功: applicationId={}, newStatus={}", applicationId, request.getStatus());
    }

    /**
     * 撤回申请（求职者）
     */
    @Transactional
    public void withdrawApplication(Long applicationId, Long applicantId) {
        JobApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请记录不存在"));

        if (!application.getApplicant().getId().equals(applicantId)) {
            throw new RuntimeException("无权撤回此申请");
        }

        if (application.getStatus() != JobApplication.ApplicationStatus.PENDING) {
            throw new RuntimeException("该申请已处理，无法撤回");
        }

        application.setStatus(JobApplication.ApplicationStatus.WITHDRAWN);
        applicationRepository.save(application);

        // 更新职位申请数
        Job job = application.getJob();
        job.setApplyCount(Math.max(0, job.getApplyCount() - 1));
        jobRepository.save(job);

        log.info("申请撤回成功: applicationId={}", applicationId);
    }

    /**
     * 转换为Response DTO
     */
    private JobApplicationDTO.Response convertToResponse(JobApplication application) {
        return JobApplicationDTO.Response.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .companyName(application.getJob().getCompanyName())
                .applicantId(application.getApplicant().getId())
                .applicantName(application.getApplicant().getRealName())
                .applicantEmail(application.getApplicant().getEmail())
                .resumeUrl(application.getResumeUrl())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus().name())
                .employerFeedback(application.getEmployerFeedback())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .processedAt(application.getProcessedAt())
                .build();
    }

    /**
     * 转换为JobSeekerResponse DTO
     */
    private JobApplicationDTO.JobSeekerResponse convertToJobSeekerResponse(JobApplication application) {
        Job job = application.getJob();
        return JobApplicationDTO.JobSeekerResponse.builder()
                .id(application.getId())
                .jobId(job.getId())
                .jobTitle(job.getTitle())
                .companyName(job.getCompanyName())
                .location(job.getLocation())
                .salaryRange(formatSalaryRange(job.getSalaryMin(), job.getSalaryMax()))
                .status(application.getStatus().name())
                .createdAt(application.getCreatedAt())
                .build();
    }

    /**
     * 转换为EmployerResponse DTO
     */
    private JobApplicationDTO.EmployerResponse convertToEmployerResponse(JobApplication application) {
        User applicant = application.getApplicant();
        JobSeekerProfile profile = profileRepository.findByUserId(applicant.getId()).orElse(null);

        return JobApplicationDTO.EmployerResponse.builder()
                .id(application.getId())
                .jobId(application.getJob().getId())
                .jobTitle(application.getJob().getTitle())
                .applicantId(applicant.getId())
                .applicantName(applicant.getRealName() != null ? applicant.getRealName() : applicant.getUsername())
                .applicantEmail(applicant.getEmail())
                .applicantPhone(applicant.getPhone())
                .applicantEducation(profile != null ? profile.getEducation() : null)
                .applicantExperience(profile != null ? profile.getWorkExperience() : null)
                .resumeUrl(application.getResumeUrl())
                .coverLetter(application.getCoverLetter())
                .status(application.getStatus().name())
                .employerFeedback(application.getEmployerFeedback())
                .createdAt(application.getCreatedAt())
                .updatedAt(application.getUpdatedAt())
                .build();
    }

    private String formatSalaryRange(String min, String max) {
        if (min == null && max == null) {
            return "薪资面议";
        }
        if (min == null) {
            return max + "以下";
        }
        if (max == null) {
            return min + "以上";
        }
        return min + " - " + max;
    }

    // ==================== 管理员功能 ====================

    public long countApplications() {
        return applicationRepository.count();
    }

    public long countTodayNewApplications() {
        return applicationRepository.countTodayNewApplications();
    }

    public Page<JobApplication> findAllForAdmin(int page, int size, String status, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // 简化处理
        return applicationRepository.findAll(pageable);
    }
}
