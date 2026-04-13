package com.jobsearch.service;

import com.jobsearch.dto.AuthenticationRequest;
import com.jobsearch.dto.AuthenticationResponse;
import com.jobsearch.dto.RegisterRequest;
import com.jobsearch.entity.JobSeekerProfile;
import com.jobsearch.entity.User;
import com.jobsearch.repository.JobSeekerProfileRepository;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 认证服务类
 * 处理用户注册和登录认证逻辑
 * 集成Spring Security和JWT实现无状态认证
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final JobSeekerProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * 用户注册
     * 1. 检查邮箱是否已注册
     * 2. 加密用户密码
     * 3. 创建用户账户
     * 4. 为求职者自动创建个人资料
     * 5. 生成JWT Token
     *
     * @param request 注册请求DTO，包含用户基本信息
     * @return 认证响应，包含JWT Token和用户信息
     * @throws RuntimeException 如果邮箱已注册则抛出异常
     */
    public AuthenticationResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        var user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .userRole(request.getUserRole())
                .isActive(true)
                .isVerified(false)
                .build();

        var savedUser = userRepository.save(user);

        if (request.getUserRole() == User.UserRole.JOB_SEEKER) {
            var profile = new JobSeekerProfile();
            profile.setUserId(savedUser.getId());
            profileRepository.save(profile);
        }

        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .userRole(savedUser.getUserRole())
                .build();
    }

    /**
     * 用户登录认证
     * 1. 使用AuthenticationManager验证用户名密码
     * 2. 验证成功后生成JWT Token
     * 3. 返回认证响应
     *
     * @param request 认证请求DTO，包含邮箱和密码
     * @return 认证响应，包含JWT Token和用户信息
     */
    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .userRole(user.getUserRole())
                .build();
    }
}