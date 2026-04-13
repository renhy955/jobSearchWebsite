package com.jobsearch.service;

import com.jobsearch.dto.JobDTO;
import com.jobsearch.dto.PageResponse;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 职位服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    /**
     * 创建职位
     */
    @Transactional
    public JobDTO.Response createJob(Long employerId, JobDTO.CreateRequest request) {
        User employer = userRepository.findById(employerId)
                .orElseThrow(() -> new RuntimeException("雇主不存在"));

        Job job = Job.builder()
                .title(request.getTitle())
                .employer(employer)
                .companyName(request.getCompanyName())
                .industry(request.getIndustry())
                .jobType(request.getJobType())
                .experienceRequired(request.getExperienceRequired())
                .educationRequired(request.getEducationRequired())
                .salaryMin(request.getSalaryMin())
                .salaryMax(request.getSalaryMax())
                .location(request.getLocation())
                .address(request.getAddress())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .benefits(request.getBenefits())
                .recruitNumber(request.getRecruitNumber())
                .deadline(request.getDeadline())
                .status(Job.JobStatus.ACTIVE)
                .viewCount(0)
                .applyCount(0)
                .build();

        Job savedJob = jobRepository.save(job);
        log.info("职位创建成功: jobId={}, title={}", savedJob.getId(), savedJob.getTitle());

        return convertToResponse(savedJob);
    }

    /**
     * 更新职位
     */
    @Transactional
    public JobDTO.Response updateJob(Long jobId, Long employerId, JobDTO.UpdateRequest request) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        // 验证是否是该雇主的职位
        if (!job.getEmployer().getId().equals(employerId)) {
            throw new RuntimeException("无权修改此职位");
        }

        // 更新字段
        if (request.getTitle() != null) job.setTitle(request.getTitle());
        if (request.getIndustry() != null) job.setIndustry(request.getIndustry());
        if (request.getJobType() != null) job.setJobType(request.getJobType());
        if (request.getExperienceRequired() != null) job.setExperienceRequired(request.getExperienceRequired());
        if (request.getEducationRequired() != null) job.setEducationRequired(request.getEducationRequired());
        if (request.getSalaryMin() != null) job.setSalaryMin(request.getSalaryMin());
        if (request.getSalaryMax() != null) job.setSalaryMax(request.getSalaryMax());
        if (request.getLocation() != null) job.setLocation(request.getLocation());
        if (request.getAddress() != null) job.setAddress(request.getAddress());
        if (request.getDescription() != null) job.setDescription(request.getDescription());
        if (request.getRequirements() != null) job.setRequirements(request.getRequirements());
        if (request.getBenefits() != null) job.setBenefits(request.getBenefits());
        if (request.getRecruitNumber() != null) job.setRecruitNumber(request.getRecruitNumber());
        if (request.getDeadline() != null) job.setDeadline(request.getDeadline());
        if (request.getStatus() != null) job.setStatus(Job.JobStatus.valueOf(request.getStatus()));

        Job savedJob = jobRepository.save(job);
        log.info("职位更新成功: jobId={}", jobId);

        return convertToResponse(savedJob);
    }

    /**
     * 删除职位
     */
    @Transactional
    public void deleteJob(Long jobId, Long employerId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        if (!job.getEmployer().getId().equals(employerId)) {
            throw new RuntimeException("无权删除此职位");
        }

        job.setStatus(Job.JobStatus.DELETED);
        jobRepository.save(job);
        log.info("职位删除成功: jobId={}", jobId);
    }

    /**
     * 获取职位详情
     */
    @Transactional
    public JobDTO.Response getJobDetail(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));

        // 增加浏览次数
        job.setViewCount(job.getViewCount() + 1);
        jobRepository.save(job);

        return convertToResponse(job);
    }

    /**
     * 搜索职位
     */
    public PageResponse<JobDTO.ListResponse> searchJobs(JobDTO.SearchRequest request, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Job> jobPage = jobRepository.searchJobs(
                request.getKeyword(),
                request.getLocation(),
                request.getIndustry(),
                request.getJobType(),
                request.getExperience(),
                request.getEducation(),
                pageable
        );

        return PageResponse.of(
                jobPage.getContent().stream()
                        .map(this::convertToListResponse)
                        .collect(Collectors.toList()),
                jobPage.getNumber(),
                jobPage.getSize(),
                jobPage.getTotalElements()
        );
    }

    /**
     * 获取雇主的职位列表
     */
    public PageResponse<JobDTO.ListResponse> getEmployerJobs(Long employerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Job> jobPage = jobRepository.findByEmployerId(employerId, pageable);

        return PageResponse.of(
                jobPage.getContent().stream()
                        .map(this::convertToListResponse)
                        .collect(Collectors.toList()),
                jobPage.getNumber(),
                jobPage.getSize(),
                jobPage.getTotalElements()
        );
    }

    /**
     * 获取最新职位
     */
    public List<JobDTO.ListResponse> getLatestJobs(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return jobRepository.findLatestJobs(pageable).stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取热门职位
     */
    public List<JobDTO.ListResponse> getHotJobs(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return jobRepository.findHotJobs(pageable).stream()
                .map(this::convertToListResponse)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有职位（管理员）
     */
    public PageResponse<JobDTO.ListResponse> getAllJobs(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Job> jobPage = jobRepository.findAll(pageable);

        return PageResponse.of(
                jobPage.getContent().stream()
                        .map(this::convertToListResponse)
                        .collect(Collectors.toList()),
                jobPage.getNumber(),
                jobPage.getSize(),
                jobPage.getTotalElements()
        );
    }

    /**
     * 转换为Response DTO
     */
    private JobDTO.Response convertToResponse(Job job) {
        return JobDTO.Response.builder()
                .id(job.getId())
                .title(job.getTitle())
                .employerId(job.getEmployer().getId())
                .companyName(job.getCompanyName())
                .industry(job.getIndustry())
                .jobType(job.getJobType())
                .experienceRequired(job.getExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryRange(formatSalaryRange(job.getSalaryMin(), job.getSalaryMax()))
                .location(job.getLocation())
                .address(job.getAddress())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .benefits(job.getBenefits())
                .recruitNumber(job.getRecruitNumber())
                .deadline(job.getDeadline())
                .status(job.getStatus().name())
                .viewCount(job.getViewCount())
                .applyCount(job.getApplyCount())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    /**
     * 转换为ListResponse DTO
     */
    private JobDTO.ListResponse convertToListResponse(Job job) {
        return JobDTO.ListResponse.builder()
                .id(job.getId())
                .title(job.getTitle())
                .companyName(job.getCompanyName())
                .location(job.getLocation())
                .salaryMin(job.getSalaryMin())
                .salaryMax(job.getSalaryMax())
                .salaryRange(formatSalaryRange(job.getSalaryMin(), job.getSalaryMax()))
                .jobType(job.getJobType())
                .experienceRequired(job.getExperienceRequired())
                .educationRequired(job.getEducationRequired())
                .applyCount(job.getApplyCount())
                .createdAt(job.getCreatedAt())
                .build();
    }

    /**
     * 格式化薪资范围
     */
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

    public long countJobs() {
        return jobRepository.count();
    }

    public long countTodayNewJobs() {
        return jobRepository.countTodayNewJobs();
    }

    public Page<Job> findAllForAdmin(int page, int size, String status, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // 简化处理
        return jobRepository.findAll(pageable);
    }

    @Transactional
    public void deleteByAdmin(Long jobId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new RuntimeException("职位不存在"));
        job.setStatus(Job.JobStatus.DELETED);
        jobRepository.save(job);
    }
}
