package com.bookstore.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成密码123456的哈希值
        String password = "123456";
        String hashedPassword = encoder.encode(password);
        
        System.out.println("原始密码: " + password);
        System.out.println("哈希值: " + hashedPassword);
        System.out.println();
        
        // 验证
        boolean matches = encoder.matches(password, hashedPassword);
        System.out.println("验证结果: " + matches);
        
        // 测试旧哈希值
        String oldHash = "$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi";
        boolean matchesOld = encoder.matches(password, oldHash);
        System.out.println("\n旧哈希值匹配123456: " + matchesOld);
        
        boolean matchesPassword = encoder.matches("password", oldHash);
        System.out.println("旧哈希值匹配password: " + matchesPassword);
    }
}
