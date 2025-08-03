package com.hifly.platform.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class PaymentResponse {
    private String orderNo;
    private String paymentUrl;
    private BigDecimal amount;
}