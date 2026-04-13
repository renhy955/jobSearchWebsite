package com.jobsearch;

import com.jobsearch.dto.*;
import com.jobsearch.entity.Company;
import com.jobsearch.entity.User;
import com.jobsearch.repository.CompanyRepository;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.service.CompanyService;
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
class CompanyServiceTest {

    @Autowired
    private CompanyService companyService;

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private UserRepository userRepository;

    private User owner;

    @BeforeEach
    void setUp() {
        companyRepository.deleteAll();
        userRepository.deleteAll();

        owner = User.builder()
                .username("owner")
                .email("owner@test.com")
                .password("password")
                .role(User.UserRole.EMPLOYER)
                .status(User.UserStatus.ACTIVE)
                .build();
        owner = userRepository.save(owner);
    }

    @Test
    @DisplayName("创建公司测试")
    void testCreateCompany() {
        CompanyCreateRequest request = CompanyCreateRequest.builder()
                .name("Test Company")
                .industry("IT")
                .location("Beijing")
                .website("https://test.com")
                .description("A test company")
                .size("100-499人")
                .foundedYear(2020)
                .build();

        CompanyDTO result = companyService.createCompany(request, owner.getId());

        assertNotNull(result);
        assertEquals("Test Company", result.getName());
        assertEquals("IT", result.getIndustry());
        assertEquals("Beijing", result.getLocation());
        assertFalse(result.getIsVerified());
    }

    @Test
    @DisplayName("更新公司信息测试")
    void testUpdateCompany() {
        Company company = Company.builder()
                .name("Original Name")
                .owner(owner)
                .isVerified(false)
                .build();
        company = companyRepository.save(company);

        CompanyCreateRequest request = CompanyCreateRequest.builder()
                .name("Updated Name")
                .industry("Finance")
                .location("Shanghai")
                .build();

        CompanyDTO result = companyService.updateCompany(company.getId(), request, owner.getId());

        assertNotNull(result);
        assertEquals("Updated Name", result.getName());
        assertEquals("Finance", result.getIndustry());
    }

    @Test
    @DisplayName("获取公司详情测试")
    void testGetCompanyById() {
        Company company = Company.builder()
                .name("Test Company")
                .industry("IT")
                .owner(owner)
                .isVerified(true)
                .build();
        company = companyRepository.save(company);

        CompanyDTO result = companyService.getCompanyById(company.getId());

        assertNotNull(result);
        assertEquals("Test Company", result.getName());
        assertTrue(result.getIsVerified());
    }

    @Test
    @DisplayName("认证公司测试")
    void testVerifyCompany() {
        Company company = Company.builder()
                .name("Test Company")
                .owner(owner)
                .isVerified(false)
                .build();
        company = companyRepository.save(company);

        companyService.verifyCompany(company.getId());

        Company verified = companyRepository.findById(company.getId()).orElseThrow();
        assertTrue(verified.getIsVerified());
    }
}
