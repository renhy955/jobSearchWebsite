package com.jobsearch;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Application;
import com.jobsearch.entity.Job;
import com.jobsearch.entity.Company;
import com.jobsearch.entity.User;
import com.jobsearch.repository.*;
import com.jobsearch.service.ApplicationService;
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
class ApplicationServiceTest {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    private User applicant;
    private User employer;
    private Company company;
    private Job job;

    @BeforeEach
    void setUp() {
        applicationRepository.deleteAll();
        jobRepository.deleteAll();
        companyRepository.deleteAll();
        userRepository.deleteAll();

        applicant = User.builder()
                .username("applicant")
                .email("applicant@test.com")
                .password("password")
                .role(User.UserRole.JOB_SEEKER)
                .status(User.UserStatus.ACTIVE)
                .build();
        applicant = userRepository.save(applicant);

        employer = User.builder()
                .username("employer")
                .email("employer@test.com")
                .password("password")
                .role(User.UserRole.EMPLOYER)
                .status(User.UserStatus.ACTIVE)
                .build();
        employer = userRepository.save(employer);

        company = Company.builder()
                .name("Test Company")
                .owner(employer)
                .isVerified(true)
                .build();
        company = companyRepository.save(company);

        job = Job.builder()
                .title("Java Developer")
                .company(company)
                .status(Job.JobStatus.ACTIVE)
                .vacancies(1)
                .viewsCount(0)
                .applicationsCount(0)
                .build();
        job = jobRepository.save(job);
    }

    @Test
    @DisplayName("申请职位测试")
    void testApply() {
        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .jobId(job.getId())
                .coverLetter("I am interested in this position")
                .expectedSalary(25000.0)
                .build();

        ApplicationDTO result = applicationService.apply(request, applicant.getId());

        assertNotNull(result);
        assertEquals("PENDING", result.getStatus());
        assertEquals(applicant.getId(), result.getApplicant().getId());
        assertEquals(job.getId(), result.getJob().getId());
    }

    @Test
    @DisplayName("更新申请状态测试")
    void testUpdateStatus() {
        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .jobId(job.getId())
                .build();
        ApplicationDTO app = applicationService.apply(request, applicant.getId());

        ApplicationDTO result = applicationService.updateStatus(
                app.getId(), "REVIEWING", employer.getId(), "Under review");

        assertNotNull(result);
        assertEquals("REVIEWING", result.getStatus());
        assertNotNull(result.getReviewedAt());
    }

    @Test
    @DisplayName("撤回申请测试")
    void testWithdraw() {
        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .jobId(job.getId())
                .build();
        ApplicationDTO app = applicationService.apply(request, applicant.getId());

        applicationService.withdraw(app.getId(), applicant.getId());

        Application withdrawn = applicationRepository.findById(app.getId()).orElseThrow();
        assertEquals(Application.ApplicationStatus.WITHDRAWN, withdrawn.getStatus());
    }

    @Test
    @DisplayName("检查是否已申请测试")
    void testHasApplied() {
        assertFalse(applicationService.hasApplied(job.getId(), applicant.getId()));

        ApplicationCreateRequest request = ApplicationCreateRequest.builder()
                .jobId(job.getId())
                .build();
        applicationService.apply(request, applicant.getId());

        assertTrue(applicationService.hasApplied(job.getId(), applicant.getId()));
    }
}
