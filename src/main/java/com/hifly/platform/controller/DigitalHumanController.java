package com.hifly.platform.controller;

import com.hifly.platform.dto.request.GenerateVideoRequest;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.VideoTaskResponse;
import com.hifly.platform.service.DigitalHumanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/digital-human")
@RequiredArgsConstructor
public class DigitalHumanController {
    
    private final DigitalHumanService digitalHumanService;
    
    @PostMapping("/generate-video")
    public ApiResponse<VideoTaskResponse> generateVideo(@Valid @RequestBody GenerateVideoRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        VideoTaskResponse response = digitalHumanService.generateVideo(userId, request);
        return ApiResponse.success(response);
    }
    
    @GetMapping("/task/{taskId}")
    public ApiResponse<VideoTaskResponse> getTaskStatus(@PathVariable String taskId, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        VideoTaskResponse response = digitalHumanService.getTaskStatus(userId, taskId);
        return ApiResponse.success(response);
    }
    
    @GetMapping("/avatars")
    public ApiResponse<?> getAvatars() {
        return ApiResponse.success(digitalHumanService.getAvailableAvatars());
    }
    
    @GetMapping("/voices")
    public ApiResponse<?> getVoices() {
        return ApiResponse.success(digitalHumanService.getAvailableVoices());
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}