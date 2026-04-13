package com.jobsearch.service;

import com.jobsearch.dto.PageResponse;
import com.jobsearch.dto.UserDTO;
import com.jobsearch.entity.User;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户服务
 * 处理用户信息管理相关操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 获取当前登录用户ID
     */
    public Long getCurrentUserId() {
        UserPrincipal userPrincipal = (UserPrincipal) SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();
        return userPrincipal.getId();
    }

    /**
     * 更新用户信息
     */
    @Transactional
    public UserDTO.UserInfo updateUser(Long userId, UserDTO.UpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }

        User updatedUser = userRepository.save(user);
        log.info("用户信息更新成功: {}", updatedUser.getUsername());

        return convertToUserInfo(updatedUser);
    }

    /**
     * 修改密码
     */
    @Transactional
    public void changePassword(Long userId, UserDTO.ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 验证原密码
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("用户密码修改成功: {}", user.getUsername());
    }

    /**
     * 获取用户列表（管理员）
     */
    public PageResponse<UserDTO.UserInfo> getUserList(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<User> userPage;

        if (keyword != null && !keyword.isEmpty()) {
            userPage = userRepository.searchUsers(keyword, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        return PageResponse.of(
                userPage.getContent().stream()
                        .map(this::convertToUserInfo)
                        .toList(),
                userPage.getNumber(),
                userPage.getSize(),
                userPage.getTotalElements()
        );
    }

    /**
     * 根据ID获取用户
     */
    public UserDTO.UserInfo getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        return convertToUserInfo(user);
    }

    /**
     * 更新用户状态（管理员）
     */
    @Transactional
    public void updateUserStatus(Long userId, String status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setStatus(User.UserStatus.valueOf(status));
        userRepository.save(user);
        log.info("用户状态更新成功: {}, 新状态: {}", user.getUsername(), status);
    }

    /**
     * 删除用户（管理员）
     */
    @Transactional
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        user.setStatus(User.UserStatus.DELETED);
        userRepository.save(user);
        log.info("用户已删除: {}", user.getUsername());
    }

    /**
     * 转换为UserInfo DTO
     */
    private UserDTO.UserInfo convertToUserInfo(User user) {
        return UserDTO.UserInfo.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .realName(user.getRealName())
                .role(user.getRole().name())
                .avatar(user.getAvatar())
                .status(user.getStatus().name())
                .createdAt(user.getCreatedAt())
                .build();
    }

    // ==================== 管理员功能 ====================

    public long countUsers() {
        return userRepository.count();
    }

    public long countTodayNewUsers() {
        return userRepository.countTodayNewUsers();
    }

    public Map<String, Long> getRoleDistribution() {
        List<Object[]> results = userRepository.countByRole();
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] result : results) {
            distribution.put(result[0].toString(), (Long) result[1]);
        }
        return distribution;
    }

    public Page<User> findAllForAdmin(int page, int size, String role, String status, String keyword) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        // 这里简化处理，实际应该根据条件动态查询
        return userRepository.findAll(pageable);
    }

    @Transactional
    public User createByAdmin(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Transactional
    public User updateByAdmin(Long id, User userData) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (userData.getEmail() != null) {
            user.setEmail(userData.getEmail());
        }
        if (userData.getRole() != null) {
            user.setRole(userData.getRole());
        }
        if (userData.getPassword() != null && !userData.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userData.getPassword()));
        }
        
        return userRepository.save(user);
    }

    @Transactional
    public void toggleStatus(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        
        if (user.getStatus() == User.UserStatus.ACTIVE) {
            user.setStatus(User.UserStatus.INACTIVE);
        } else {
            user.setStatus(User.UserStatus.ACTIVE);
        }
        userRepository.save(user);
    }
}
