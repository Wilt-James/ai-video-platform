package com.hifly.platform.controller;

import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    
    private final UserService userService;
    
    /**
     * 为用户充值算力
     */
    @PostMapping("/users/{userId}/credits")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> addCredits(@PathVariable Long userId, @RequestParam BigDecimal amount) {
        userService.addCredits(userId, amount);
        return ApiResponse.success("算力充值成功");
    }
    
    /**
     * 为用户充值现金
     */
    @PostMapping("/users/{userId}/balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<String> addBalance(@PathVariable Long userId, @RequestParam BigDecimal amount) {
        userService.addBalance(userId, amount);
        return ApiResponse.success("现金充值成功");
    }
    
    /**
     * 快速为admin用户充值（临时接口）
     */
    @PostMapping("/quick-recharge")
    public ApiResponse<String> quickRecharge() {
        // 查找admin用户
        try {
            userService.addCredits(1L, BigDecimal.valueOf(1000)); // 假设admin用户ID是1
            userService.addBalance(1L, BigDecimal.valueOf(1000));
            return ApiResponse.success("admin用户充值成功：算力+1000，余额+1000");
        } catch (Exception e) {
            return ApiResponse.error("充值失败：" + e.getMessage());
        }
    }
}