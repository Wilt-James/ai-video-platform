package com.hifly.platform.controller;

import com.hifly.platform.dto.request.WithdrawRequest;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.ReferralStatsResponse;
import com.hifly.platform.service.ReferralService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/referral")
@RequiredArgsConstructor
public class ReferralController {
    
    private final ReferralService referralService;
    
    @GetMapping("/stats")
    public ApiResponse<ReferralStatsResponse> getReferralStats(Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        ReferralStatsResponse stats = referralService.getReferralStats(userId);
        return ApiResponse.success(stats);
    }
    
    @PostMapping("/withdraw")
    public ApiResponse<Long> createWithdrawal(@Valid @RequestBody WithdrawRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        Long withdrawalId = referralService.createWithdrawal(userId, request);
        return ApiResponse.success(withdrawalId);
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}