package com.jobsearch;

import com.jobsearch.dto.*;
import com.jobsearch.entity.User;
import com.jobsearch.exception.BadRequestException;
import com.jobsearch.repository.UserRepository;
import com.jobsearch.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("dev")
@Transactional
class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();

        testUser = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password(passwordEncoder.encode("password123"))
                .firstName("Test")
                .lastName("User")
                .phone("13800138000")
                .role(User.UserRole.JOB_SEEKER)
                .status(User.UserStatus.ACTIVE)
                .build();
        testUser = userRepository.save(testUser);

        UsernamePasswordAuthenticationToken auth = 
                new UsernamePasswordAuthenticationToken(testUser.getUsername(), null);
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @Test
    @DisplayName("获取用户详情测试")
    void testGetUserById() {
        UserDTO result = userService.getUserById(testUser.getId());

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("test@example.com", result.getEmail());
    }

    @Test
    @DisplayName("更新用户资料测试")
    void testUpdateProfile() {
        UserUpdateRequest request = UserUpdateRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .phone("13900139000")
                .bio("Updated bio")
                .build();

        UserDTO result = userService.updateProfile(request);

        assertNotNull(result);
        assertEquals("Updated", result.getFirstName());
        assertEquals("Name", result.getLastName());
        assertEquals("13900139000", result.getPhone());
    }

    @Test
    @DisplayName("修改密码测试")
    void testChangePassword() {
        userService.changePassword("password123", "newpassword");

        User updated = userRepository.findById(testUser.getId()).orElseThrow();
        assertTrue(passwordEncoder.matches("newpassword", updated.getPassword()));
    }

    @Test
    @DisplayName("修改密码错误原密码测试")
    void testChangePasswordWrongOldPassword() {
        assertThrows(BadRequestException.class, () -> 
            userService.changePassword("wrongpassword", "newpassword")
        );
    }

    @Test
    @DisplayName("更新用户状态测试")
    void testUpdateUserStatus() {
        userService.updateUserStatus(testUser.getId(), "BANNED");

        User updated = userRepository.findById(testUser.getId()).orElseThrow();
        assertEquals(User.UserStatus.BANNED, updated.getStatus());
    }

    @Test
    @DisplayName("按角色获取用户测试")
    void testGetUsersByRole() {
        var users = userService.getUsersByRole("JOB_SEEKER");

        assertFalse(users.isEmpty());
        assertEquals(1, users.size());
        assertEquals("testuser", users.get(0).getUsername());
    }

    @Test
    @DisplayName("获取用户列表测试")
    void testGetAllUsers() {
        PageResponse<UserDTO> result = userService.getAllUsers(
                PageRequest.of(0, 10, Sort.by("createdAt").descending()));

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(1, result.getTotalElements());
    }
}
