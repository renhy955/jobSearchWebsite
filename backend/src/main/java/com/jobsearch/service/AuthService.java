package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.entity.Skill;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.repository.SkillRepository;
import com.jobsearch.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("用户名已被使用");
        }
        
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("邮箱已被注册");
        }
        
        User.UserRole role;
        try {
            role = User.UserRole.valueOf(request.getRole().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("无效的用户角色");
        }
        
        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .role(role)
                .status(User.UserStatus.ACTIVE)
                .build();
        
        user = userRepository.save(user);
        
        String token = tokenProvider.generateToken(user.getUsername(), user.getRole().name());
        
        return AuthResponse.of(token, tokenProvider.getExpiration(), convertToDTO(user));
    }
    
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        User user = userRepository.findByUsernameOrEmail(request.getUsername(), request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        String token = tokenProvider.generateToken(user.getUsername(), user.getRole().name());
        
        return AuthResponse.of(token, tokenProvider.getExpiration(), convertToDTO(user));
    }
    
    public UserDTO getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("用户不存在"));
        
        return convertToDTO(user);
    }
    
    private UserDTO convertToDTO(User user) {
        Set<SkillDTO> skills = user.getSkills() != null 
                ? user.getSkills().stream()
                    .map(s -> SkillDTO.builder()
                            .id(s.getId())
                            .name(s.getName())
                            .category(s.getCategory())
                            .build())
                    .collect(Collectors.toSet())
                : new HashSet<>();
        
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .avatar(user.getAvatar())
                .bio(user.getBio())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .skills(skills)
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
