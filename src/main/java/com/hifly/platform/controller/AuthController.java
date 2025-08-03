package com.hifly.platform.controller;

import com.hifly.platform.dto.request.LoginRequest;
import com.hifly.platform.dto.request.RegisterRequest;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.LoginResponse;
import com.hifly.platform.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    @PostMapping("/register")
    public ApiResponse<Long> register(@Valid @RequestBody RegisterRequest request) {
        Long userId = userService.register(request);
        return ApiResponse.success(userId);
    }
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        request.setIpAddress(getClientIP(httpRequest));
        LoginResponse response = userService.login(request);
        return ApiResponse.success(response);
    }
    
    @GetMapping("/login")
    public ApiResponse<String> loginInfo() {
        return ApiResponse.success("请使用POST方法登录。测试账号: admin/123456 或 test/123456");
    }
    
    private String getClientIP(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }
}