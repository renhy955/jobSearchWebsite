package com.jobsearch;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.Company;
import com.jobsearch.entity.User;
import com.jobsearch.entity.JobCategory;
import com.jobsearch.repository.*;
import com.jobsearch.service.JobService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class JobServiceTest {

    @Autowired
    private JobService jobService;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JobCategoryRepository categoryRepository;

    private User testUser;
    private Company testCompany;
    private JobCategory testCategory;

    @BeforeEach
    void setUp() {
        jobRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();
        categoryRepository.deleteAll();

        testUser = User.builder()
                .username("employer")
                .email("employer@test.com")
                .password("password")
                .role(User.UserRole.EMPLOYER)
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);

        testCompany = Company.builder()
                .name("Test Company")
                .industry("IT")
                .location("Beijing")
                .owner(testUser)
                .isVerified(true)
                .build();
        testCompany = companyRepository.save(testCompany);

        testCategory = JobCategory.builder()
                .name("技术开发")
                .description("软件开发相关职位")
                .isActive(true)
                .build();
        testCategory = categoryRepository.save(testCategory);
    }

    @Test
    @DisplayName("创建职位测试")
    void testCreateJob() {
        JobCreateRequest request = JobCreateRequest.builder()
                .title("Java Developer")
                .description("Java开发工程师")
                .requirements("3年以上Java开发经验")
                .location("Beijing")
                .jobType("全职")
                .experienceLevel("3-5年")
                .minSalary(20000.0)
                .maxSalary(30000.0)
                .companyId(testCompany.getId())
                .categoryId(testCategory.getId())
                .vacancies(2)
                .build();

        JobDTO job = jobService.createJob(request, testUser.getId());

        assertNotNull(job);
        assertEquals("Java Developer", job.getTitle());
        assertEquals("Beijing", job.getLocation());
        assertEquals("全职", job.getJobType());
        assertEquals("ACTIVE", job.getStatus());
        assertEquals(testCompany.getId(), job.getCompany().getId());
    }

    @Test
    @DisplayName("搜索职位测试")
    void testSearchJobs() {
        createTestJob("Java Developer", "Beijing", "全职");
        createTestJob("Python Developer", "Shanghai", "全职");
        createTestJob("Java Architect", "Beijing", "全职");

        JobSearchRequest request = JobSearchRequest.builder()
                .keyword("Java")
                .location("Beijing")
                .page(0)
                .size(10)
                .build();

        PageResponse<JobDTO> result = jobService.searchJobs(request);

        assertNotNull(result);
        assertTrue(result.getContent().size() >= 2);
    }

    @Test
    @DisplayName("获取职位详情测试")
    void testGetJobById() {
        Job job = createTestJob("Java Developer", "Beijing", "全职");

        JobDTO result = jobService.getJobById(job.getId());

        assertNotNull(result);
        assertEquals("Java Developer", result.getTitle());
    }

    @Test
    @DisplayName("获取推荐职位测试")
    void testGetFeaturedJobs() {
        Job job1 = createTestJob("Job 1", "Beijing", "全职");
        job1.setIsFeatured(true);
        jobRepository.save(job1);

        Job job2 = createTestJob("Job 2", "Shanghai", "全职");
        job2.setIsFeatured(true);
        jobRepository.save(job2);

        var featuredJobs = jobService.getFeaturedJobs();

        assertEquals(2, featuredJobs.size());
    }

    @Test
    @DisplayName("更新职位状态测试")
    void testUpdateJobStatus() {
        Job job = createTestJob("Java Developer", "Beijing", "全职");

        jobService.updateJobStatus(job.getId(), "CLOSED");

        Job updated = jobRepository.findById(job.getId()).orElseThrow();
        assertEquals(Job.JobStatus.CLOSED, updated.getStatus());
    }

    private Job createTestJob(String title, String location, String jobType) {
        Job job = Job.builder()
                .title(title)
                .description("Test job description")
                .location(location)
                .jobType(jobType)
                .company(testCompany)
                .status(Job.JobStatus.ACTIVE)
                .vacancies(1)
                .viewsCount(0)
                .applicationsCount(0)
                .build();
        return jobRepository.save(job);
    }
}
