package com.hifly.platform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
@EqualsAndHashCode(callSuper = true)
public class Order extends BaseEntity {
    
    @Column(name = "order_no", unique = true, nullable = false, length = 32)
    private String orderNo;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount; // 订单金额
    
    @Column(name = "credits_amount", nullable = false)
    private Integer creditsAmount; // 购买的算力数量
    
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false)
    private PaymentMethod paymentMethod;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(name = "payment_time")
    private LocalDateTime paymentTime;
    
    @Column(name = "transaction_id", length = 100)
    private String transactionId; // 第三方支付交易号
    
    @Column(name = "referrer_id")
    private Long referrerId; // 推荐人ID
    
    @Column(name = "commission_amount", precision = 10, scale = 2)
    private BigDecimal commissionAmount; // 佣金金额
    
    @Column(columnDefinition = "TEXT")
    private String remark; // 备注
    
    public enum PaymentMethod {
        ALIPAY, WECHAT, BANK_CARD
    }
    
    public enum OrderStatus {
        PENDING, PAID, CANCELLED, REFUNDED
    }
}