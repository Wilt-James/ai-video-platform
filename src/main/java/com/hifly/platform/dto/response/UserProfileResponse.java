package com.hifly.platform.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private String phone;
    private String avatarUrl;
    private BigDecimal credits;
    private BigDecimal balance;
    private String referralCode;
    private BigDecimal totalEarnings;
    private String role;
    private String status;
}