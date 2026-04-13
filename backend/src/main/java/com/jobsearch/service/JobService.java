package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.JobCategory;
import com.jobsearch.entity.Skill;
import com.jobsearch.entity.Company;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {
    
    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;
    private final JobCategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public JobDTO createJob(JobCreateRequest request, Long userId) {
        Company company = companyRepository.findById(request.getCompanyId())
                .orElseThrow(() -> new ResourceNotFoundException("公司", "ID", request.getCompanyId()));
        
        if (!company.getOwner().getId().equals(userId)) {
            throw new BadRequestException("您没有权限为该公司发布职位");
        }
        
        Job job = Job.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .responsibilities(request.getResponsibilities())
                .location(request.getLocation())
                .jobType(request.getJobType())
                .experienceLevel(request.getExperienceLevel())
                .salaryRange(request.getSalaryRange())
                .minSalary(request.getMinSalary())
                .maxSalary(request.getMaxSalary())
                .currency(request.getCurrency() != null ? request.getCurrency() : "CNY")
                .company(company)
                .applicationDeadline(request.getApplicationDeadline())
                .vacancies(request.getVacancies() != null ? request.getVacancies() : 1)
                .isFeatured(request.getIsFeatured() != null ? request.getIsFeatured() : false)
                .isUrgent(request.getIsUrgent() != null ? request.getIsUrgent() : false)
                .status(Job.JobStatus.ACTIVE)
                .build();
        
        if (request.getCategoryId() != null) {
            JobCategory category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("职位类别", "ID", request.getCategoryId()));
            job.setCategory(category);
        }
        
        if (request.getSkillIds() != null && !request.getSkillIds().isEmpty()) {
            Set<Skill> skills = new HashSet<>(skillRepository.findAllById(request.getSkillIds()));
            job.setSkills(skills);
        }
        
        job = jobRepository.save(job);
        return convertToDTO(job);
    }
    
    @Transactional
    public JobDTO updateJob(Long jobId, JobCreateRequest request, Long userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", jobId));
        
        if (!job.getCompany().getOwner().getId().equals(userId)) {
            throw new BadRequestException("您没有权限修改该职位");
        }
        
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setResponsibilities(request.getResponsibilities());
        job.setLocation(request.getLocation());
        job.setJobType(request.getJobType());
        job.setExperienceLevel(request.getExperienceLevel());
        job.setSalaryRange(request.getSalaryRange());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());
        job.setCurrency(request.getCurrency());
        job.setApplicationDeadline(request.getApplicationDeadline());
        job.setVacancies(request.getVacancies());
        job.setIsFeatured(request.getIsFeatured());
        job.setIsUrgent(request.getIsUrgent());
        
        if (request.getCategoryId() != null) {
            JobCategory category = categoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("职位类别", "ID", request.getCategoryId()));
            job.setCategory(category);
        }
        
        if (request.getSkillIds() != null) {
            Set<Skill> skills = new HashSet<>(skillRepository.findAllById(request.getSkillIds()));
            job.setSkills(skills);
        }
        
        job = jobRepository.save(job);
        return convertToDTO(job);
    }
    
    @Transactional
    public void deleteJob(Long jobId, Long userId) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", jobId));
        
        if (!job.getCompany().getOwner().getId().equals(userId)) {
            throw new BadRequestException("您没有权限删除该职位");
        }
        
        job.setStatus(Job.JobStatus.ARCHIVED);
        jobRepository.save(job);
    }
    
    public JobDTO getJobById(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", id));
        
        jobRepository.incrementViewsCount(id);
        
        return convertToDTO(job);
    }
    
    public PageResponse<JobDTO> searchJobs(JobSearchRequest request) {
        Specification<Job> spec = Specification.where(null);
        
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.or(
                    cb.like(cb.lower(root.get("title")), "%" + request.getKeyword().toLowerCase() + "%"),
                    cb.like(cb.lower(root.get("description")), "%" + request.getKeyword().toLowerCase() + "%")
                )
            );
        }
        
        if (request.getLocation() != null && !request.getLocation().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.like(cb.lower(root.get("location")), "%" + request.getLocation().toLowerCase() + "%")
            );
        }
        
        if (request.getJobType() != null && !request.getJobType().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("jobType"), request.getJobType())
            );
        }
        
        if (request.getExperienceLevel() != null && !request.getExperienceLevel().isEmpty()) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("experienceLevel"), request.getExperienceLevel())
            );
        }
        
        if (request.getCategoryId() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("category").get("id"), request.getCategoryId())
            );
        }
        
        if (request.getMinSalary() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.greaterThanOrEqualTo(root.get("minSalary"), request.getMinSalary())
            );
        }
        
        if (request.getMaxSalary() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.lessThanOrEqualTo(root.get("maxSalary"), request.getMaxSalary())
            );
        }
        
        if (request.getCompanyId() != null) {
            spec = spec.and((root, query, cb) -> 
                cb.equal(root.get("company").get("id"), request.getCompanyId())
            );
        }
        
        spec = spec.and((root, query, cb) -> 
            cb.equal(root.get("status"), Job.JobStatus.ACTIVE)
        );
        
        Sort sort = Sort.by(
            request.getSortDirection().equals("ASC") ? Sort.Direction.ASC : Sort.Direction.DESC,
            request.getSortBy()
        );
        
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize(), sort);
        
        Page<Job> jobPage = jobRepository.findAll(spec, pageable);
        
        List<JobDTO> jobs = jobPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(jobs, jobPage.getNumber(), jobPage.getSize(), jobPage.getTotalElements());
    }
    
    public List<JobDTO> getFeaturedJobs() {
        return jobRepository.findByIsFeaturedTrue().stream()
                .filter(j -> j.getStatus() == Job.JobStatus.ACTIVE)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<JobDTO> getUrgentJobs() {
        return jobRepository.findByIsUrgentTrue().stream()
                .filter(j -> j.getStatus() == Job.JobStatus.ACTIVE)
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public PageResponse<JobDTO> getJobsByCompany(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Job> jobPage = jobRepository.findByCompanyId(companyId, pageable);
        
        List<JobDTO> jobs = jobPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(jobs, jobPage.getNumber(), jobPage.getSize(), jobPage.getTotalElements());
    }
    
    public List<String> getAllLocations() {
        return jobRepository.findAllLocations();
    }
    
    public List<String> getAllJobTypes() {
        return jobRepository.findAllJobTypes();
    }
    
    public List<String> getAllExperienceLevels() {
        return jobRepository.findAllExperienceLevels();
    }
    
    @Transactional
    public void updateJobStatus(Long jobId, String status) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", jobId));
        
        Job.JobStatus jobStatus = Job.JobStatus.valueOf(status.toUpperCase());
        job.setStatus(jobStatus);
        jobRepository.save(job);
    }
    
    private JobDTO convertToDTO(Job job) {
        Set<SkillDTO> skills = job.getSkills() != null 
                ? job.getSkills().stream()
                    .map(s -> SkillDTO.builder()
                            .id(s.getId())
                            .name(s.getName())
                            .category(s.getCategory())
                            .build())
                    .collect(Collectors.toSet())
                : new HashSet<>();
        
        CompanyDTO companyDTO = null;
        if (job.getCompany() != null) {
            companyDTO = CompanyDTO.builder()
                    .id(job.getCompany().getId())
                    .name(job.getCompany().getName())
                    .industry(job.getCompany().getIndustry())
                    .location(job.getCompany().getLocation())
                    .website(job.getCompany().getWebsite())
                    .logo(job.getCompany().getLogo())
                    .description(job.getCompany().getDescription())
                    .size(job.getCompany().getSize())
                    .foundedYear(job.getCompany().getFoundedYear())
                    .isVerified(job.getCompany().getIsVerified())
                    .build();
        }
        
        JobCategoryDTO categoryDTO = null;
        if (job.getCategory() != null) {
            categoryDTO = JobCategoryDTO.builder()
                    .id(job.getCategory().getId())
                    .name(job.getCategory().getName())
                    .description(job.getCategory().getDescription())
                    .icon(job.getCategory().getIcon())
                    .parentId(job.getCategory().getParentId())
                    .sortOrder(job.getCategory().getSortOrder())
                    .isActive(job.getCategory().getIsActive())
                    .build();
        }
        
        return JobDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .requirements(job.getRequirements())
                .responsibilities(job.getResponsibilities())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .experienceLevel(job.getExperienceLevel())
                .salaryRange(job.getSalaryRange())
                .minSalary(job.getMinSalary())
                .maxSalary(job.getMaxSalary())
                .currency(job.getCurrency())
                .company(companyDTO)
                .category(categoryDTO)
                .skills(skills)
                .status(job.getStatus().name())
                .isFeatured(job.getIsFeatured())
                .isUrgent(job.getIsUrgent())
                .applicationDeadline(job.getApplicationDeadline())
                .vacancies(job.getVacancies())
                .viewsCount(job.getViewsCount())
                .applicationsCount(job.getApplicationsCount())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }
}
