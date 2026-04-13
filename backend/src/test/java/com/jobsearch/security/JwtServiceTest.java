package com.jobsearch.security;

import com.jobsearch.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtService单元测试
 *
 * @author JobSearch Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    private UserDetails userDetails;

    /**
     * 测试前初始化测试数据和配置
     */
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(jwtService, "secretKey",
                "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 86400000L);

        userDetails = User.builder()
                .id(1L)
                .email("test@example.com")
                .password("password")
                .firstName("Test")
                .lastName("User")
                .userRole(User.UserRole.JOB_SEEKER)
                .build();
    }

    /**
     * 测试：生成Token成功
     */
    @Test
    void generateToken_ShouldCreateValidToken() {
        String token = jwtService.generateToken(userDetails);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    /**
     * 测试：从Token中正确提取用户名
     */
    @Test
    void extractUsername_ShouldReturnCorrectEmail() {
        String token = jwtService.generateToken(userDetails);

        String username = jwtService.extractUsername(token);

        assertEquals("test@example.com", username);
    }

    /**
     * 测试：验证合法Token返回true
     */
    @Test
    void isTokenValid_WithValidToken_ShouldReturnTrue() {
        String token = jwtService.generateToken(userDetails);

        boolean isValid = jwtService.isTokenValid(token, userDetails);

        assertTrue(isValid);
    }

    /**
     * 测试：验证不匹配用户的Token返回false
     */
    @Test
    void isTokenValid_WithWrongUser_ShouldReturnFalse() {
        String token = jwtService.generateToken(userDetails);

        UserDetails wrongUser = User.builder()
                .email("wrong@example.com")
                .password("password")
                .firstName("Wrong")
                .lastName("User")
                .build();

        boolean isValid = jwtService.isTokenValid(token, wrongUser);

        assertFalse(isValid);
    }

    /**
     * 测试：提取Claim功能正常
     */
    @Test
    void extractClaim_ShouldExtractSubjectCorrectly() {
        String token = jwtService.generateToken(userDetails);

        String subject = jwtService.extractClaim(token, claims -> claims.getSubject());

        assertEquals("test@example.com", subject);
    }
}