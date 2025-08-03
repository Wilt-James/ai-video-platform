package com.hifly.platform.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.service.ExtensionService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/extension")
@RequiredArgsConstructor
public class ExtensionController {
    
    private final ExtensionService extensionService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @GetMapping("/functions")
    public ApiResponse<Map<String, String>> getAvailableFunctions() {
        Map<String, String> functions = extensionService.getAvailableFunctions();
        return ApiResponse.success(functions);
    }
    
    @PostMapping("/execute/{functionName}")
    public ApiResponse<Object> executeFunction(
            @PathVariable String functionName,
            @RequestBody JsonNode params,
            Authentication authentication) {
        
        Long userId = getUserIdFromAuthentication(authentication);
        ((ObjectNode) params).put("userId", userId);
        
        Object result = extensionService.executeFunction(functionName, params);
        return ApiResponse.success(result);
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}