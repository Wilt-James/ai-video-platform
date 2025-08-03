package com.hifly.platform.config;

import com.hifly.platform.entity.User;
import com.hifly.platform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        initializeTestUser();
    }
    
    private void initializeTestUser() {
        // 检查是否已存在测试用户
        if (userRepository.existsByUsername("admin")) {
            log.info("测试用户已存在，跳过初始化");
            return;
        }
        
        // 创建管理员测试用户
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@hifly.cc");
        admin.setPassword(passwordEncoder.encode("123456"));
        admin.setPhone("13800138000");
        admin.setReferralCode("ADMIN001");
        admin.setCredits(BigDecimal.valueOf(1000));
        admin.setBalance(BigDecimal.valueOf(100));
        admin.setRole(User.UserRole.ADMIN);
        admin.setStatus(User.UserStatus.ACTIVE);
        
        userRepository.save(admin);
        log.info("创建测试管理员用户: admin/123456");
        
        // 创建普通测试用户
        User testUser = new User();
        testUser.setUsername("test");
        testUser.setEmail("test@hifly.cc");
        testUser.setPassword(passwordEncoder.encode("123456"));
        testUser.setPhone("13800138001");
        testUser.setReferralCode("TEST001");
        testUser.setCredits(BigDecimal.valueOf(100));
        testUser.setBalance(BigDecimal.valueOf(10));
        testUser.setRole(User.UserRole.USER);
        testUser.setStatus(User.UserStatus.ACTIVE);
        
        userRepository.save(testUser);
        log.info("创建测试普通用户: test/123456");
    }
}