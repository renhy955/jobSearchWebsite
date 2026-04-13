package com.jobsearch.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobsearch.entity.Job;
import com.jobsearch.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * JobController集成测试
 * 使用Spring Boot Test和MockMvc测试API接口
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@SpringBootTest
@AutoConfigureMockMvc
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    private Job testJob1;
    private Job testJob2;

    /**
     * 测试前初始化测试数据
     */
    @BeforeEach
    void setUp() {
        testJob1 = new Job();
        testJob1.setId(1L);
        testJob1.setTitle("高级Java开发工程师");
        testJob1.setDescription("负责后端服务开发");
        testJob1.setLocation("北京");
        testJob1.setIndustry("互联网");
        testJob1.setJobType(Job.JobType.FULL_TIME);
        testJob1.setSalaryMin(new BigDecimal("30"));
        testJob1.setSalaryMax(new BigDecimal("50"));
        testJob1.setStatus(Job.JobStatus.ACTIVE);

        testJob2 = new Job();
        testJob2.setId(2L);
        testJob2.setTitle("前端开发工程师");
        testJob2.setDescription("负责前端页面开发");
        testJob2.setLocation("上海");
        testJob2.setIndustry("互联网");
        testJob2.setJobType(Job.JobType.FULL_TIME);
        testJob2.setSalaryMin(new BigDecimal("20"));
        testJob2.setSalaryMax(new BigDecimal("35"));
        testJob2.setStatus(Job.JobStatus.ACTIVE);
    }

    /**
     * 测试：获取所有职位列表API
     * 验证：返回状态200，分页数据正确
     */
    @Test
    void getAllJobs_ShouldReturnPagedJobs() throws Exception {
        List<Job> jobs = Arrays.asList(testJob1, testJob2);
        Page<Job> jobPage = new PageImpl<>(jobs);

        when(jobService.getAllActiveJobs(anyInt(), anyInt())).thenReturn(jobPage);

        mockMvc.perform(get("/api/jobs")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[0].title").value("高级Java开发工程师"));
    }

    /**
     * 测试：搜索职位API
     */
    @Test
    void searchJobs_WithKeyword_ShouldReturnMatchingJobs() throws Exception {
        List<Job> jobs = List.of(testJob1);
        Page<Job> jobPage = new PageImpl<>(jobs);

        when(jobService.searchJobs(any(), any(), any(), any(), anyInt(), anyInt())).thenReturn(jobPage);

        mockMvc.perform(get("/api/jobs/search")
                        .param("keyword", "Java")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].title").value("高级Java开发工程师"));
    }

    /**
     * 测试：根据ID获取职位详情API
     */
    @Test
    void getJobById_WhenExists_ShouldReturnJob() throws Exception {
        when(jobService.getJobById(1L)).thenReturn(Optional.of(testJob1));

        mockMvc.perform(get("/api/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("高级Java开发工程师"))
                .andExpect(jsonPath("$.location").value("北京"));
    }

    /**
     * 测试：职位不存在时返回404
     */
    @Test
    void getJobById_WhenNotExists_ShouldReturnNotFound() throws Exception {
        when(jobService.getJobById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/jobs/999"))
                .andExpect(status().isNotFound());
    }

    /**
     * 测试：获取所有行业列表API
     */
    @Test
    void getIndustries_ShouldReturnAllIndustries() throws Exception {
        List<String> industries = Arrays.asList("互联网", "金融", "教育");
        when(jobService.getAllIndustries()).thenReturn(industries);

        mockMvc.perform(get("/api/jobs/industries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0]").value("互联网"));
    }

    /**
     * 测试：获取所有地点列表API
     */
    @Test
    void getLocations_ShouldReturnAllLocations() throws Exception {
        List<String> locations = Arrays.asList("北京", "上海", "深圳");
        when(jobService.getAllLocations()).thenReturn(locations);

        mockMvc.perform(get("/api/jobs/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0]").value("北京"));
    }
}