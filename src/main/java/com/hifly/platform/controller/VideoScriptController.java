package com.hifly.platform.controller;

import com.hifly.platform.dto.request.ExtractTextRequest;
import com.hifly.platform.dto.request.RewriteScriptRequest;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.VideoScriptResponse;
import com.hifly.platform.entity.VideoScript;
import com.hifly.platform.service.VideoScriptService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/video-scripts")
@RequiredArgsConstructor
public class VideoScriptController {
    
    private final VideoScriptService videoScriptService;
    
    @PostMapping("/extract")
    public ApiResponse<VideoScriptResponse> extractText(@Valid @RequestBody ExtractTextRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        VideoScriptResponse response = videoScriptService.extractTextFromUrl(userId, request);
        return ApiResponse.success(response);
    }
    
    @PostMapping("/rewrite")
    public ApiResponse<VideoScriptResponse> rewriteScript(@Valid @RequestBody RewriteScriptRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        VideoScriptResponse response = videoScriptService.rewriteScript(userId, request);
        return ApiResponse.success(response);
    }
    
    @GetMapping
    public ApiResponse<Page<VideoScriptResponse>> getScripts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String type,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuthentication(authentication);
        Pageable pageable = PageRequest.of(page, size);
        VideoScript.ScriptType scriptType = type != null ? VideoScript.ScriptType.valueOf(type.toUpperCase()) : null;
        
        Page<VideoScriptResponse> scripts = videoScriptService.getUserScripts(userId, scriptType, pageable);
        return ApiResponse.success(scripts);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<VideoScriptResponse> getScript(@PathVariable Long id, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        VideoScriptResponse script = videoScriptService.getScript(userId, id);
        return ApiResponse.success(script);
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}