package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.SavedJob;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.User;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.repository.SavedJobRepository;
import com.jobsearch.repository.JobRepository;
import com.jobsearch.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SavedJobService {
    
    private final SavedJobRepository savedJobRepository;
    private final JobRepository jobRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public void saveJob(Long jobId, Long userId) {
        if (savedJobRepository.existsByUserIdAndJobId(userId, jobId)) {
            throw new BadRequestException("您已收藏过该职位");
        }
        
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("职位", "ID", jobId));
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", userId));
        
        SavedJob savedJob = SavedJob.builder()
                .job(job)
                .user(user)
                .build();
        
        savedJobRepository.save(savedJob);
    }
    
    @Transactional
    public void unsaveJob(Long jobId, Long userId) {
        savedJobRepository.deleteByUserIdAndJobId(userId, jobId);
    }
    
    public boolean isSaved(Long jobId, Long userId) {
        return savedJobRepository.existsByUserIdAndJobId(userId, jobId);
    }
    
    public PageResponse<JobDTO> getSavedJobs(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("savedAt").descending());
        Page<SavedJob> savedJobPage = savedJobRepository.findByUserId(userId, pageable);
        
        List<JobDTO> jobs = savedJobPage.getContent().stream()
                .map(savedJob -> convertJobToDTO(savedJob.getJob()))
                .collect(Collectors.toList());
        
        return PageResponse.of(jobs, savedJobPage.getNumber(), savedJobPage.getSize(), savedJobPage.getTotalElements());
    }
    
    private JobDTO convertJobToDTO(Job job) {
        return JobDTO.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .jobType(job.getJobType())
                .experienceLevel(job.getExperienceLevel())
                .salaryRange(job.getSalaryRange())
                .minSalary(job.getMinSalary())
                .maxSalary(job.getMaxSalary())
                .currency(job.getCurrency())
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
