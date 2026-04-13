package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Application;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.User;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApplicationService {
    
    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public ApplicationDTO apply(ApplicationCreateRequest request, Long userId) {
        Job job = jobRepository.findById(request.getJobId())
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", request.getJobId()));
        
        if (job.getStatus() != Job.JobStatus.ACTIVE) {
            throw new BadRequestException("该职位已关闭申请");
        }
        
        if (applicationRepository.existsByJobIdAndApplicantId(request.getJobId(), userId)) {
            throw new BadRequestException("您已申请过该职位");
        }
        
        User applicant = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", userId));
        
        Application application = Application.builder()
                .job(job)
                .applicant(applicant)
                .coverLetter(request.getCoverLetter())
                .resumeUrl(request.getResumeUrl())
                .expectedSalary(request.getExpectedSalary())
                .status(Application.ApplicationStatus.PENDING)
                .build();
        
        application = applicationRepository.save(application);
        jobRepository.incrementApplicationsCount(request.getJobId());
        
        return convertToDTO(application);
    }
    
    @Transactional
    public ApplicationDTO updateStatus(Long applicationId, String status, Long reviewerId, String notes) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("申请", "ID", applicationId));
        
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", reviewerId));
        
        Application.ApplicationStatus newStatus = Application.ApplicationStatus.valueOf(status.toUpperCase());
        application.setStatus(newStatus);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(reviewer);
        if (notes != null) {
            application.setNotes(notes);
        }
        
        application = applicationRepository.save(application);
        return convertToDTO(application);
    }
    
    @Transactional
    public void withdraw(Long applicationId, Long userId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("申请", "ID", applicationId));
        
        if (!application.getApplicant().getId().equals(userId)) {
            throw new BadRequestException("您没有权限撤回该申请");
        }
        
        application.setStatus(Application.ApplicationStatus.WITHDRAWN);
        applicationRepository.save(application);
    }
    
    public ApplicationDTO getById(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("申请", "ID", id));
        return convertToDTO(application);
    }
    
    public PageResponse<ApplicationDTO> getByApplicant(Long applicantId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
        Page<Application> applicationPage = applicationRepository.findByApplicantId(applicantId, pageable);
        
        List<ApplicationDTO> applications = applicationPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(applications, applicationPage.getNumber(), applicationPage.getSize(), applicationPage.getTotalElements());
    }
    
    public PageResponse<ApplicationDTO> getByJob(Long jobId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
        Page<Application> applicationPage = applicationRepository.findByJobId(jobId, pageable);
        
        List<ApplicationDTO> applications = applicationPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(applications, applicationPage.getNumber(), applicationPage.getSize(), applicationPage.getTotalElements());
    }
    
    public PageResponse<ApplicationDTO> getByCompany(Long companyId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("appliedAt").descending());
        Page<Application> applicationPage = applicationRepository.findByCompanyId(companyId, pageable);
        
        List<ApplicationDTO> applications = applicationPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        return PageResponse.of(applications, applicationPage.getNumber(), applicationPage.getSize(), applicationPage.getTotalElements());
    }
    
    public boolean hasApplied(Long jobId, Long userId) {
        return applicationRepository.existsByJobIdAndApplicantId(jobId, userId);
    }
    
    private ApplicationDTO convertToDTO(Application application) {
        JobDTO jobDTO = null;
        if (application.getJob() != null) {
            Job job = application.getJob();
            jobDTO = JobDTO.builder()
                    .id(job.getId())
                    .title(job.getTitle())
                    .location(job.getLocation())
                    .jobType(job.getJobType())
                    .salaryRange(job.getSalaryRange())
                    .build();
            
            if (job.getCompany() != null) {
                jobDTO.setCompany(CompanyDTO.builder()
                        .id(job.getCompany().getId())
                        .name(job.getCompany().getName())
                        .logo(job.getCompany().getLogo())
                        .build());
            }
        }
        
        UserDTO applicantDTO = null;
        if (application.getApplicant() != null) {
            User applicant = application.getApplicant();
            applicantDTO = UserDTO.builder()
                    .id(applicant.getId())
                    .username(applicant.getUsername())
                    .email(applicant.getEmail())
                    .firstName(applicant.getFirstName())
                    .lastName(applicant.getLastName())
                    .avatar(applicant.getAvatar())
                    .phone(applicant.getPhone())
                    .build();
        }
        
        UserDTO reviewerDTO = null;
        if (application.getReviewedBy() != null) {
            User reviewer = application.getReviewedBy();
            reviewerDTO = UserDTO.builder()
                    .id(reviewer.getId())
                    .username(reviewer.getUsername())
                    .firstName(reviewer.getFirstName())
                    .lastName(reviewer.getLastName())
                    .build();
        }
        
        return ApplicationDTO.builder()
                .id(application.getId())
                .job(jobDTO)
                .applicant(applicantDTO)
                .coverLetter(application.getCoverLetter())
                .resumeUrl(application.getResumeUrl())
                .expectedSalary(application.getExpectedSalary())
                .status(application.getStatus().name())
                .appliedAt(application.getAppliedAt())
                .updatedAt(application.getUpdatedAt())
                .reviewedAt(application.getReviewedAt())
                .reviewedBy(reviewerDTO)
                .notes(application.getNotes())
                .build();
    }
}
