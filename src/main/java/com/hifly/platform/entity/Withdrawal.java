package com.hifly.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "withdrawals")
@EqualsAndHashCode(callSuper = true)
public class Withdrawal extends BaseEntity {
    
    @Column(name = "withdrawal_no", unique = true, nullable = false, length = 32)
    private String withdrawalNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount; // 提现金额
    
    @Enumerated(EnumType.STRING)
    @Column(name = "withdrawal_method", nullable = false)
    private WithdrawalMethod withdrawalMethod;
    
    @Column(name = "account_info", nullable = false, length = 200)
    private String accountInfo; // 提现账户信息
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WithdrawalStatus status = WithdrawalStatus.PENDING;
    
    @Column(name = "processed_time")
    private LocalDateTime processedTime;
    
    @Column(name = "processed_by")
    private Long processedBy; // 处理人ID
    
    @Column(columnDefinition = "TEXT")
    private String remark; // 备注/拒绝原因
    
    public enum WithdrawalMethod {
        ALIPAY, WECHAT, BANK_CARD
    }
    
    public enum WithdrawalStatus {
        PENDING, APPROVED, REJECTED, COMPLETED
    }
}