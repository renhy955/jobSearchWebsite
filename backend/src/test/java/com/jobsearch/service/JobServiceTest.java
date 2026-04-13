package com.jobsearch.service;

import com.jobsearch.entity.Job;
import com.jobsearch.repository.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * JobService单元测试
 * 使用Mockito进行Mock依赖注入
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private JobService jobService;

    private Job testJob;

    /**
     * 测试前初始化测试数据
     */
    @BeforeEach
    void setUp() {
        testJob = new Job();
        testJob.setId(1L);
        testJob.setTitle("高级前端开发工程师");
        testJob.setDescription("负责公司Web产品的前端开发");
        testJob.setLocation("北京");
        testJob.setIndustry("互联网");
        testJob.setJobType(Job.JobType.FULL_TIME);
        testJob.setSalaryMin(new BigDecimal("25"));
        testJob.setSalaryMax(new BigDecimal("40"));
        testJob.setStatus(Job.JobStatus.ACTIVE);
        testJob.setViewsCount(0);
    }

    /**
     * 测试：根据ID获取职位成功
     * 验证：1. 返回值正确  2. 浏览次数增加  3. save方法被调用
     */
    @Test
    void getJobById_ShouldReturnJobAndIncrementViews() {
        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));

        Optional<Job> result = jobService.getJobById(1L);

        assertTrue(result.isPresent());
        assertEquals("高级前端开发工程师", result.get().getTitle());
        assertEquals(1, result.get().getViewsCount());
        verify(jobRepository, times(1)).save(testJob);
    }

    /**
     * 测试：职位不存在时返回空Optional
     */
    @Test
    void getJobById_WhenNotFound_ShouldReturnEmpty() {
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<Job> result = jobService.getJobById(999L);

        assertFalse(result.isPresent());
    }

    /**
     * 测试：搜索职位功能
     */
    @Test
    void searchJobs_ShouldReturnPagedResults() {
        List<Job> jobs = Arrays.asList(testJob, new Job());
        Page<Job> jobPage = new PageImpl<>(jobs);

        when(jobRepository.searchJobs(any(), any(), any(), any(), any(Pageable.class)))
                .thenReturn(jobPage);

        Page<Job> result = jobService.searchJobs("前端", "北京", "互联网", Job.JobType.FULL_TIME, 0, 10);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
    }

    /**
     * 测试：创建新职位
     */
    @Test
    void createJob_ShouldSaveAndReturnJob() {
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        Job result = jobService.createJob(testJob);

        assertNotNull(result);
        assertEquals("高级前端开发工程师", result.getTitle());
        verify(jobRepository, times(1)).save(testJob);
    }

    /**
     * 测试：更新职位成功
     */
    @Test
    void updateJob_ShouldUpdateAndReturnJob() {
        Job updatedJob = new Job();
        updatedJob.setTitle("更新的职位标题");
        updatedJob.setLocation("上海");

        when(jobRepository.findById(1L)).thenReturn(Optional.of(testJob));
        when(jobRepository.save(any(Job.class))).thenReturn(testJob);

        Job result = jobService.updateJob(1L, updatedJob);

        assertEquals("更新的职位标题", result.getTitle());
        assertEquals("上海", result.getLocation());
    }

    /**
     * 测试：更新职位时职位不存在抛出异常
     */
    @Test
    void updateJob_WhenNotFound_ShouldThrowException() {
        when(jobRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            jobService.updateJob(999L, new Job());
        });
    }

    /**
     * 测试：删除职位
     */
    @Test
    void deleteJob_ShouldCallRepositoryDelete() {
        jobService.deleteJob(1L);

        verify(jobRepository, times(1)).deleteById(1L);
    }

    /**
     * 测试：获取所有行业列表
     */
    @Test
    void getAllIndustries_ShouldReturnDistinctIndustries() {
        List<String> industries = Arrays.asList("互联网", "金融", "教育");
        when(jobRepository.findAllIndustries()).thenReturn(industries);

        List<String> result = jobService.getAllIndustries();

        assertEquals(3, result.size());
        assertTrue(result.contains("互联网"));
    }

    /**
     * 测试：根据公司ID获取职位列表
     */
    @Test
    void getJobsByCompanyId_ShouldReturnCompanyJobs() {
        List<Job> jobs = Arrays.asList(testJob);
        when(jobRepository.findByCompanyId(1L)).thenReturn(jobs);

        List<Job> result = jobService.getJobsByCompanyId(1L);

        assertEquals(1, result.size());
        assertEquals("高级前端开发工程师", result.get(0).getTitle());
    }
}