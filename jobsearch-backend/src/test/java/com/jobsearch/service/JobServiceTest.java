package com.jobsearch.service;

import com.jobsearch.entity.Job;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobRepository;
import com.jobsearch.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JobService jobService;

    private Job testJob;
    private User testEmployer;

    @BeforeEach
    void setUp() {
        testEmployer = new User();
        testEmployer.setId(1L);
        testEmployer.setUsername("employer");
        testEmployer.setRole("EMPLOYER");

        testJob = new Job();
        testJob.setId(1L);
        testJob.setTitle("Java开发工程师");
        testJob.setCompanyName("测试公司");
        testJob.setIndustry("互联网");
        testJob.setLocation("北京");
        testJob.setJobType("全职");
        testJob.setStatus("ACTIVE");
        testJob.setEmployer(testEmployer);
    }

    @Test
    void findById_WhenJobExists_ReturnsJob() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));

        Optional<Job> result = jobService.findById(1L);

        assertTrue(result.isPresent());
        assertEquals("Java开发工程师", result.get().getTitle());
    }

    @Test
    void findById_WhenJobNotExists_ReturnsEmpty() {
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Job> result = jobService.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void searchJobs_ReturnsPagedJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        Page<Job> jobPage = new PageImpl<>(jobs, PageRequest.of(0, 10), 1);
        
        when(jobRepository.findAll(any(Specification.class), any(PageRequest.class))).thenReturn(jobPage);

        Page<Job> result = jobService.searchJobs(null, null, null, null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    @Test
    void findByEmployer_ReturnsEmployerJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        when(jobRepository.findByEmployerId(1L)).thenReturn(jobs);

        List<Job> result = jobService.findByEmployer(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Java开发工程师", result.get(0).getTitle());
    }

    @Test
    void saveJob_Success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(testEmployer));
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        Job result = jobService.save(testJob, 1L);

        assertNotNull(result);
        assertEquals("Java开发工程师", result.getTitle());
        verify(jobRepository, times(1)).save(any(Job.class));
    }

    @Test
    void updateJob_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        Job updatedJob = new Job();
        updatedJob.setTitle("高级Java开发工程师");
        updatedJob.setCompanyName("测试公司");
        updatedJob.setIndustry("互联网");
        updatedJob.setLocation("北京");
        updatedJob.setJobType("全职");
        updatedJob.setStatus("ACTIVE");

        Job result = jobService.update(1L, updatedJob, 1L);

        assertNotNull(result);
        assertEquals("高级Java开发工程师", result.getTitle());
    }

    @Test
    void deleteJob_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));
        doNothing().when(jobRepository).delete(testJob);

        jobService.delete(1L, 1L);

        verify(jobRepository, times(1)).delete(testJob);
    }

    @Test
    void incrementViewCount_Success() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        jobService.incrementViewCount(1L);

        assertEquals(1, testJob.getViewCount());
        verify(jobRepository, times(1)).save(testJob);
    }

    @Test
    void findAllForAdmin_ReturnsPagedJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        Page<Job> jobPage = new PageImpl<>(jobs, PageRequest.of(0, 10), 1);
        
        when(jobRepository.findAll(any(PageRequest.class))).thenReturn(jobPage);

        Page<Job> result = jobService.findAllForAdmin(0, 10, null, null);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
