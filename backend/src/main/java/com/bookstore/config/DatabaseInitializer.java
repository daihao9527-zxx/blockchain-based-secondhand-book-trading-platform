package com.bookstore.config;

import com.bookstore.entity.Book;
import com.bookstore.entity.User;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DatabaseInitializer {

    @Bean
    CommandLineRunner initDatabase(UserRepository userRepository, 
                                   BookRepository bookRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            // 检查是否已初始化
            if (userRepository.count() > 0) {
                System.out.println("数据库已初始化，跳过数据插入");
                return;
            }

            System.out.println("开始初始化数据库...");

            // 创建admin用户
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setEmail("admin@bookstore.com");
            admin.setWalletAddress("0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266");
            admin = userRepository.save(admin);
            System.out.println("创建admin用户成功");

            // 创建20本图书
            Long adminId = admin.getId();
            String adminWallet = admin.getWalletAddress();

            // 计算机类图书（10种）
            createBook(bookRepository, "深入理解计算机系统", new BigDecimal("0.01"), 30, 
                "经典计算机系统教材，深入讲解计算机系统的底层原理", adminId, adminWallet);
            createBook(bookRepository, "算法导论", new BigDecimal("0.015"), 30,
                "算法领域的圣经，全面介绍各种算法设计与分析技术", adminId, adminWallet);
            createBook(bookRepository, "操作系统概念", new BigDecimal("0.012"), 30,
                "操作系统经典教材，系统讲解操作系统的核心概念", adminId, adminWallet);
            createBook(bookRepository, "计算机网络", new BigDecimal("0.01"), 30,
                "网络基础必读，详细介绍计算机网络的原理与应用", adminId, adminWallet);
            createBook(bookRepository, "数据库系统概念", new BigDecimal("0.011"), 30,
                "数据库理论与实践，全面讲解数据库系统的设计与实现", adminId, adminWallet);
            createBook(bookRepository, "离散数学及其应用", new BigDecimal("0.009"), 30,
                "计算机数学基础，涵盖逻辑、集合、图论等内容", adminId, adminWallet);
            createBook(bookRepository, "计算机组成与设计", new BigDecimal("0.013"), 30,
                "硬件原理详解，深入讲解计算机硬件的组成与设计", adminId, adminWallet);
            createBook(bookRepository, "计算机程序的构造和解释", new BigDecimal("0.014"), 30,
                "SICP经典教材，讲解程序设计的核心思想", adminId, adminWallet);
            createBook(bookRepository, "密码学", new BigDecimal("0.01"), 30,
                "信息安全基础，介绍密码学的基本原理与应用", adminId, adminWallet);
            createBook(bookRepository, "代码大全", new BigDecimal("0.012"), 30,
                "软件开发实践指南，涵盖软件构建的各个方面", adminId, adminWallet);

            // 大学学习类图书（10种）
            createBook(bookRepository, "高等数学（上册）", new BigDecimal("0.008"), 30,
                "大学数学基础课程，涵盖微积分、极限、导数等内容", adminId, adminWallet);
            createBook(bookRepository, "线性代数", new BigDecimal("0.007"), 30,
                "大学数学核心课程，讲解矩阵、向量空间、线性变换等", adminId, adminWallet);
            createBook(bookRepository, "概率论与数理统计", new BigDecimal("0.009"), 30,
                "统计学基础教材，介绍概率论和统计推断方法", adminId, adminWallet);
            createBook(bookRepository, "大学物理（力学篇）", new BigDecimal("0.01"), 30,
                "大学物理基础课程，讲解经典力学和运动学原理", adminId, adminWallet);
            createBook(bookRepository, "大学英语综合教程1", new BigDecimal("0.006"), 30,
                "大学英语必修教材，提升英语听说读写综合能力", adminId, adminWallet);
            createBook(bookRepository, "马克思主义基本原理", new BigDecimal("0.005"), 30,
                "思政必修课程，系统学习马克思主义基本理论", adminId, adminWallet);
            createBook(bookRepository, "中国近现代史纲要", new BigDecimal("0.005"), 30,
                "历史必修课程，了解中国近现代历史发展脉络", adminId, adminWallet);
            createBook(bookRepository, "毛泽东思想和中国特色社会主义理论", new BigDecimal("0.006"), 30,
                "思政核心课程，学习中国特色社会主义理论体系", adminId, adminWallet);
            createBook(bookRepository, "大学生心理健康教育", new BigDecimal("0.004"), 30,
                "心理健康必修课，帮助大学生建立健康心理状态", adminId, adminWallet);
            createBook(bookRepository, "大学体育与健康", new BigDecimal("0.005"), 30,
                "体育必修课程，培养运动技能和健康生活习惯", adminId, adminWallet);

            System.out.println("数据库初始化完成！共创建20本图书");
            System.out.println("admin账户: admin / 123456");
            System.out.println("admin钱包地址: " + adminWallet);
        };
    }

    private void createBook(BookRepository repository, String title, BigDecimal price, 
                           int stock, String description, Long sellerId, String sellerAddress) {
        Book book = new Book();
        book.setTitle(title);
        book.setPrice(price);
        book.setStock(stock);
        book.setDescription(description);
        book.setSellerId(sellerId);
        book.setSellerAddress(sellerAddress);
        book.setStatus("active");
        repository.save(book);
    }
}
