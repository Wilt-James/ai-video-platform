package com.hifly.platform.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额必须大于0")
    private BigDecimal amount;
    
    @NotBlank(message = "提现方式不能为空")
    private String method; // ALIPAY, WECHAT, BANK_CARD
    
    @NotBlank(message = "账户信息不能为空")
    private String accountInfo; // 提现账户信息
}