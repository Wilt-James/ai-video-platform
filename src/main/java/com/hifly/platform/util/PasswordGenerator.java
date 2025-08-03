package com.hifly.platform.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String password = "123456";
        String encodedPassword = encoder.encode(password);
        
        System.out.println("原密码: " + password);
        System.out.println("BCrypt加密后: " + encodedPassword);
        
        // 验证密码是否正确
        boolean matches = encoder.matches(password, encodedPassword);
        System.out.println("密码验证: " + matches);
        
        // 测试之前的哈希值
        String oldHash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi";
        boolean oldMatches = encoder.matches(password, oldHash);
        System.out.println("旧哈希验证: " + oldMatches);
    }
}