package com.jobsearch;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("用户注册测试")
    void testRegister() {
        RegisterRequest request = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .role("JOB_SEEKER")
                .firstName("Test")
                .lastName("User")
                .build();

        AuthResponse response = authService.register(request);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertNotNull(response.getUser());
        assertEquals("testuser", response.getUser().getUsername());
        assertEquals("test@example.com", response.getUser().getEmail());
        assertEquals("JOB_SEEKER", response.getUser().getRole());

        User savedUser = userRepository.findByUsername("testuser").orElse(null);
        assertNotNull(savedUser);
        assertTrue(passwordEncoder.matches("password123", savedUser.getPassword()));
    }

    @Test
    @DisplayName("重复用户名注册测试")
    void testRegisterDuplicateUsername() {
        RegisterRequest request1 = RegisterRequest.builder()
                .username("testuser")
                .email("test1@example.com")
                .password("password123")
                .role("JOB_SEEKER")
                .build();
        authService.register(request1);

        RegisterRequest request2 = RegisterRequest.builder()
                .username("testuser")
                .email("test2@example.com")
                .password("password123")
                .role("JOB_SEEKER")
                .build();

        assertThrows(Exception.class, () -> authService.register(request2));
    }

    @Test
    @DisplayName("用户登录测试")
    void testLogin() {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .role("JOB_SEEKER")
                .build();
        authService.register(registerRequest);

        LoginRequest loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("password123")
                .build();

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertNotNull(response.getToken());
        assertEquals("testuser", response.getUser().getUsername());
    }

    @Test
    @DisplayName("错误密码登录测试")
    void testLoginWrongPassword() {
        RegisterRequest registerRequest = RegisterRequest.builder()
                .username("testuser")
                .email("test@example.com")
                .password("password123")
                .role("JOB_SEEKER")
                .build();
        authService.register(registerRequest);

        LoginRequest loginRequest = LoginRequest.builder()
                .username("testuser")
                .password("wrongpassword")
                .build();

        assertThrows(Exception.class, () -> authService.login(loginRequest));
    }
}
