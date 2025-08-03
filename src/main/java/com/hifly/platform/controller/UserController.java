package com.hifly.platform.controller;

import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.UserProfileResponse;
import com.hifly.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/profile")
    public ApiResponse<UserProfileResponse> getProfile(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        UserProfileResponse profile = userService.getUserProfile(userId);
        return ApiResponse.success(profile);
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}