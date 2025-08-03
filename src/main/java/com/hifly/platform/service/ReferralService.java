package com.hifly.platform.service;

import com.hifly.platform.dto.request.WithdrawRequest;
import com.hifly.platform.dto.response.ReferralStatsResponse;
import com.hifly.platform.entity.User;
import com.hifly.platform.entity.Withdrawal;
import com.hifly.platform.exception.BusinessException;
import com.hifly.platform.repository.OrderRepository;
import com.hifly.platform.repository.UserRepository;
import com.hifly.platform.repository.WithdrawalRepository;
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
public class ReferralService {
    
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final WithdrawalRepository withdrawalRepository;
    
    @Value("${business.referral.min-withdraw-amount}")
    private BigDecimal minWithdrawAmount;
    
    @Transactional
    public void addCommission(Long referrerId, BigDecimal commissionAmount) {
        User referrer = userRepository.findById(referrerId)
                .orElseThrow(() -> new BusinessException("推荐人不存在"));
        
        referrer.setBalance(referrer.getBalance().add(commissionAmount));
        referrer.setTotalEarnings(referrer.getTotalEarnings().add(commissionAmount));
        userRepository.save(referrer);
        
        log.info("用户 {} 获得推荐佣金: {}", referrer.getUsername(), commissionAmount);
    }
    
    public ReferralStatsResponse getReferralStats(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 计算推荐人数
        long referralCount = userRepository.countByReferredBy(user.getReferralCode());
        
        // 计算总佣金
        BigDecimal totalCommission = orderRepository.getTotalCommissionByReferrer(userId);
        if (totalCommission == null) {
            totalCommission = BigDecimal.ZERO;
        }
        
        return ReferralStatsResponse.builder()
                .referralCode(user.getReferralCode())
                .referralCount(referralCount)
                .totalEarnings(user.getTotalEarnings())
                .currentBalance(user.getBalance())
                .totalCommission(totalCommission)
                .build();
    }
    
    @Transactional
    public Long createWithdrawal(Long userId, WithdrawRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查余额
        if (user.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("余额不足");
        }
        
        // 检查最小提现金额
        if (request.getAmount().compareTo(minWithdrawAmount) < 0) {
            throw new BusinessException("提现金额不能小于" + minWithdrawAmount + "元");
        }
        
        // 扣除余额
        user.setBalance(user.getBalance().subtract(request.getAmount()));
        userRepository.save(user);
        
        // 创建提现记录
        Withdrawal withdrawal = new Withdrawal();
        withdrawal.setWithdrawalNo(generateWithdrawalNo());
        withdrawal.setUserId(userId);
        withdrawal.setAmount(request.getAmount());
        withdrawal.setWithdrawalMethod(Withdrawal.WithdrawalMethod.valueOf(request.getMethod().toUpperCase()));
        withdrawal.setAccountInfo(request.getAccountInfo());
        
        withdrawal = withdrawalRepository.save(withdrawal);
        log.info("用户 {} 申请提现: {}", user.getUsername(), request.getAmount());
        
        return withdrawal.getId();
    }
    
    private String generateWithdrawalNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return "W" + timestamp + uuid;
    }
}