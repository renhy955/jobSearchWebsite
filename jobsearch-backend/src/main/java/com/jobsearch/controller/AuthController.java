package com.jobsearch.controller;

import com.jobsearch.dto.ApiResponse;
import com.jobsearch.dto.UserDTO;
import com.jobsearch.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户注册、登录等认证相关请求
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO.UserInfo>> register(
            @Valid @RequestBody UserDTO.RegisterRequest request) {
        UserDTO.UserInfo userInfo = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("注册成功", userInfo));
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserDTO.LoginResponse>> login(
            @Valid @RequestBody UserDTO.LoginRequest request) {
        UserDTO.LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("登录成功", response));
    }
}
