package com.hifly.platform.controller;

import com.hifly.platform.dto.request.CreateOrderRequest;
import com.hifly.platform.dto.response.ApiResponse;
import com.hifly.platform.dto.response.PaymentResponse;
import com.hifly.platform.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {
    
    private final PaymentService paymentService;
    
    @PostMapping("/create-order")
    public ApiResponse<PaymentResponse> createOrder(@Valid @RequestBody CreateOrderRequest request, Authentication authentication) {
        Long userId = getUserIdFromAuthentication(authentication);
        PaymentResponse response = paymentService.createOrder(userId, request);
        return ApiResponse.success(response);
    }
    
    @PostMapping("/callback/alipay")
    public String alipayCallback(@RequestParam String out_trade_no, 
                                @RequestParam String trade_no,
                                @RequestParam String trade_status) {
        try {
            paymentService.handlePaymentCallback(out_trade_no, trade_no, trade_status);
            return "success";
        } catch (Exception e) {
            return "fail";
        }
    }
    
    @PostMapping("/callback/wechat")
    public String wechatCallback(@RequestBody String xmlData) {
        try {
            // TODO: 解析微信支付回调XML数据
            // paymentService.handlePaymentCallback(orderNo, transactionId, status);
            return "<xml><return_code><![CDATA[SUCCESS]]></return_code></xml>";
        } catch (Exception e) {
            return "<xml><return_code><![CDATA[FAIL]]></return_code></xml>";
        }
    }
    
    private Long getUserIdFromAuthentication(Authentication authentication) {
        return Long.valueOf(authentication.getName());
    }
}