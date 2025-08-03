package com.hifly.platform.service;

import com.hifly.platform.dto.request.RegisterRequest;
import com.hifly.platform.dto.request.LoginRequest;
import com.hifly.platform.dto.response.LoginResponse;
import com.hifly.platform.dto.response.UserProfileResponse;
import com.hifly.platform.entity.User;
import com.hifly.platform.exception.BusinessException;
import com.hifly.platform.repository.UserRepository;
import com.hifly.platform.util.JwtUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    
    @Transactional
    public Long register(RegisterRequest request) {
        // 检查用户名和邮箱是否已存在
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已存在");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhone(request.getPhone());
        user.setReferralCode(generateReferralCode());
        
        // 处理推荐码
        if (request.getReferralCode() != null && !request.getReferralCode().isEmpty()) {
            if (userRepository.existsByReferralCode(request.getReferralCode())) {
                user.setReferredBy(request.getReferralCode());
            }
        }
        
        user = userRepository.save(user);
        log.info("用户注册成功: {}", user.getUsername());
        return user.getId();
    }
    
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        
        if (user.getStatus() != User.UserStatus.ACTIVE) {
            throw new BusinessException("账户已被禁用");
        }
        
        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(request.getIpAddress());
        userRepository.save(user);
        
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole().name());
        
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
    
    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return UserProfileResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatarUrl(user.getAvatarUrl())
                .credits(user.getCredits())
                .balance(user.getBalance())
                .referralCode(user.getReferralCode())
                .totalEarnings(user.getTotalEarnings())
                .role(user.getRole().name())
                .status(user.getStatus().name())
                .build();
    }
    
    @Transactional
    public void addCredits(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setCredits(user.getCredits().add(amount));
        userRepository.save(user);
        log.info("用户 {} 增加算力: {}", user.getUsername(), amount);
    }
    
    @Transactional
    public void addBalance(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        user.setBalance(user.getBalance().add(amount));
        userRepository.save(user);
        log.info("用户 {} 增加余额: {}", user.getUsername(), amount);
    }
    
    @Transactional
    public void deductCredits(Long userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        if (user.getCredits().compareTo(amount) < 0) {
            throw new BusinessException("算力余额不足");
        }
        
        user.setCredits(user.getCredits().subtract(amount));
        userRepository.save(user);
        log.info("用户 {} 扣除算力: {}", user.getUsername(), amount);
    }
    
    private String generateReferralCode() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        
        do {
            code.setLength(0);
            for (int i = 0; i < 8; i++) {
                code.append(characters.charAt(random.nextInt(characters.length())));
            }
        } while (userRepository.existsByReferralCode(code.toString()));
        
        return code.toString();
    }
}