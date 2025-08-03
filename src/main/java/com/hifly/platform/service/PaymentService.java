package com.hifly.platform.service;
import com.hifly.platform.dto.request.CreateOrderRequest;
import com.hifly.platform.dto.response.PaymentResponse;
import com.hifly.platform.entity.Order;
import com.hifly.platform.entity.User;
import com.hifly.platform.exception.BusinessException;
import com.hifly.platform.repository.OrderRepository;
import com.hifly.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {
    
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final ReferralService referralService;
    
    @Value("${business.referral.commission-rate}")
    private BigDecimal commissionRate;
    
    @Transactional
    public PaymentResponse createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setCreditsAmount(request.getCreditsAmount());
        order.setPaymentMethod(Order.PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase()));
        
        // 处理推荐关系
        if (user.getReferredBy() != null) {
            User referrer = userRepository.findByReferralCode(user.getReferredBy()).orElse(null);
            if (referrer != null) {
                order.setReferrerId(referrer.getId());
                order.setCommissionAmount(request.getAmount().multiply(commissionRate));
            }
        }
        
        order = orderRepository.save(order);
        
        // 生成支付链接（这里使用模拟支付）
        String paymentUrl = generatePaymentUrl(order);
        
        return PaymentResponse.builder()
                .orderNo(order.getOrderNo())
                .paymentUrl(paymentUrl)
                .amount(order.getAmount())
                .build();
    }
    
    @Transactional
    public void handlePaymentCallback(String orderNo, String transactionId, String status) {
        Order order = orderRepository.findById(Long.valueOf(orderNo))
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        if (order.getStatus() == Order.OrderStatus.PAID) {
            log.warn("订单已支付，忽略回调: {}", orderNo);
            return;
        }
        
        if ("SUCCESS".equals(status)) {
            // 支付成功
            order.setStatus(Order.OrderStatus.PAID);
            order.setPaymentTime(LocalDateTime.now());
            order.setTransactionId(transactionId);
            orderRepository.save(order);
            
            // 增加用户算力
            userService.addCredits(order.getUserId(), BigDecimal.valueOf(order.getCreditsAmount()));
            
            // 处理推荐佣金
            if (order.getReferrerId() != null && order.getCommissionAmount() != null) {
                referralService.addCommission(order.getReferrerId(), order.getCommissionAmount());
            }
            
            log.info("订单支付成功: {}", orderNo);
        } else {
            // 支付失败
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);
            log.info("订单支付失败: {}", orderNo);
        }
    }
    
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + uuid;
    }
    
    private String generatePaymentUrl(Order order) {
        // 这里应该调用真实的支付接口生成支付链接
        // 示例：支付宝、微信支付等
        switch (order.getPaymentMethod()) {
            case ALIPAY:
                return generateAlipayUrl(order);
            case WECHAT:
                return generateWechatUrl(order);
            default:
                throw new BusinessException("不支持的支付方式");
        }
    }
    
    private String generateAlipayUrl(Order order) {
        // TODO: 集成支付宝支付
        return "https://openapi.alipay.com/gateway.do?...";
    }
    
    private String generateWechatUrl(Order order) {
        // TODO: 集成微信支付
        return "https://api.mch.weixin.qq.com/pay/unifiedorder?...";
    }
}