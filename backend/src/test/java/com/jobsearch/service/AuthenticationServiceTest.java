package com.jobsearch.service;

import com.jobsearch.dto.AuthenticationRequest;
import com.jobsearch.dto.AuthenticationResponse;
import com.jobsearch.dto.RegisterRequest;
import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobSeekerProfileRepository;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * AuthenticationService单元测试
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JobSeekerProfileRepository profileRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User testUser;
    private RegisterRequest registerRequest;
    private AuthenticationRequest authRequest;

    /**
     * 测试前初始化测试数据
     */
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .firstName("张")
                .lastName("三")
                .email("zhangsan@example.com")
                .password("encodedPassword")
                .userRole(User.UserRole.JOB_SEEKER)
                .build();

        registerRequest = new RegisterRequest();
        registerRequest.setFirstName("张");
        registerRequest.setLastName("三");
        registerRequest.setEmail("zhangsan@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setUserRole(User.UserRole.JOB_SEEKER);

        authRequest = new AuthenticationRequest();
        authRequest.setEmail("zhangsan@example.com");
        authRequest.setPassword("password123");
    }

    /**
     * 测试：用户注册成功
     * 验证：1. 密码被加密  2. 用户被保存  3. 求职者资料被创建  4. Token被生成
     */
    @Test
    void register_WhenEmailNotExists_ShouldCreateUserAndReturnToken() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwtToken");

        AuthenticationResponse response = authenticationService.register(registerRequest);

        assertNotNull(response);
        assertEquals("jwtToken", response.getToken());
        assertEquals("zhangsan@example.com", response.getEmail());
        assertEquals(User.UserRole.JOB_SEEKER, response.getUserRole());

        verify(userRepository, times(1)).save(any(User.class));
        verify(profileRepository, times(1)).save(any(JobSeekerProfile.class));
        verify(jwtService, times(1)).generateToken(any(User.class));
    }

    /**
     * 测试：邮箱已注册时抛出异常
     */
    @Test
    void register_WhenEmailExists_ShouldThrowException() {
        when(userRepository.existsByEmail(anyString())).thenReturn(true);

        assertThrows(RuntimeException.class, () -> {
            authenticationService.register(registerRequest);
        });

        verify(userRepository, never()).save(any(User.class));
    }

    /**
     * 测试：雇主用户注册不创建求职者资料
     */
    @Test
    void register_WhenEmployer_ShouldNotCreateJobSeekerProfile() {
        registerRequest.setUserRole(User.UserRole.EMPLOYER);
        testUser.setUserRole(User.UserRole.EMPLOYER);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(jwtService.generateToken(any(User.class))).thenReturn("jwtToken");

        AuthenticationResponse response = authenticationService.register(registerRequest);

        assertNotNull(response);
        verify(profileRepository, never()).save(any(JobSeekerProfile.class));
    }

    /**
     * 测试：用户登录认证成功
     */
    @Test
    void authenticate_ShouldValidateAndReturnToken() {
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(testUser));
        when(jwtService.generateToken(any(User.class))).thenReturn("jwtToken");

        AuthenticationResponse response = authenticationService.authenticate(authRequest);

        assertNotNull(response);
        assertEquals("jwtToken", response.getToken());
        assertEquals("zhangsan@example.com", response.getEmail());

        verify(authenticationManager, times(1)).authenticate(any());
        verify(jwtService, times(1)).generateToken(testUser);
    }
}