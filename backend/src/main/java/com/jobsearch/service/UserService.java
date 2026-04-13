package com.jobsearch.service;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.entity.Skill;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.exception.ResourceNotFoundException;
import com.jobsearch.exception.UnauthorizedException;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final PasswordEncoder passwordEncoder;
    
    public UserDTO getCurrentUser() {
        User user = getAuthenticatedUser();
        return convertToDTO(user);
    }
    
    @Transactional
    public UserDTO updateProfile(UserUpdateRequest request) {
        User user = getAuthenticatedUser();
        
        if (request.getFirstName() != null) {
            user.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            user.setLastName(request.getLastName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        
        user = userRepository.save(user);
        return convertToDTO(user);
    }
    
    @Transactional
    public UserDTO updateSkills(Set<Long> skillIds) {
        User user = getAuthenticatedUser();
        
        Set<Skill> skills = new HashSet<>(skillRepository.findAllById(skillIds));
        user.setSkills(skills);
        
        user = userRepository.save(user);
        return convertToDTO(user);
    }
    
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        User user = getAuthenticatedUser();
        
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadRequestException("原密码错误");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
    
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", id));
        return convertToDTO(user);
    }
    
    public PageResponse<UserDTO> getAllUsers(Pageable pageable) {
        Page<User> userPage = userRepository.findAll(pageable);
        List<UserDTO> users = userPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return PageResponse.of(users, userPage.getNumber(), userPage.getSize(), userPage.getTotalElements());
    }
    
    public List<UserDTO> getUsersByRole(String role) {
        User.UserRole userRole = User.UserRole.valueOf(role.toUpperCase());
        return userRepository.findByRole(userRole).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void updateUserStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("用户", "ID", userId));
        
        User.UserStatus userStatus = User.UserStatus.valueOf(status.toUpperCase());
        user.setStatus(userStatus);
        userRepository.save(user);
    }
    
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UnauthorizedException("用户未登录"));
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
