package com.hifly.platform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class ReferralStatsResponse {
    private String referralCode;
    private Long referralCount;
    private BigDecimal totalEarnings;
    private BigDecimal currentBalance;
    private BigDecimal totalCommission;
}