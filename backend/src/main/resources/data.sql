-- 插入管理员用户（用于初始化图书数据）
-- 用户名: admin
-- 密码: 123456 (BCrypt加密)
-- 钱包地址: Hardhat测试网络第一个账户地址
-- 注意：此用户不会被清除脚本删除
INSERT OR IGNORE INTO user (id, username, password, email, wallet_address) 
VALUES (1, 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'admin@bookstore.com', '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266');

-- 插入10种计算机类图书，每种30本
-- 卖家为admin用户，使用其真实钱包地址
INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '深入理解计算机系统', 0.01, 30, '经典计算机系统教材，深入讲解计算机系统的底层原理', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '深入理解计算机系统');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '算法导论', 0.015, 30, '算法领域的圣经，全面介绍各种算法设计与分析技术', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '算法导论');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '操作系统概念', 0.012, 30, '操作系统经典教材，系统讲解操作系统的核心概念', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '操作系统概念');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '计算机网络', 0.01, 30, '网络基础必读，详细介绍计算机网络的原理与应用', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '计算机网络');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '数据库系统概念', 0.011, 30, '数据库理论与实践，全面讲解数据库系统的设计与实现', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '数据库系统概念');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '离散数学及其应用', 0.009, 30, '计算机数学基础，涵盖逻辑、集合、图论等内容', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '离散数学及其应用');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '计算机组成与设计', 0.013, 30, '硬件原理详解，深入讲解计算机硬件的组成与设计', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '计算机组成与设计');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '计算机程序的构造和解释', 0.014, 30, 'SICP经典教材，讲解程序设计的核心思想', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '计算机程序的构造和解释');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '密码学', 0.01, 30, '信息安全基础，介绍密码学的基本原理与应用', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '密码学');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '代码大全', 0.012, 30, '软件开发实践指南，涵盖软件构建的各个方面', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '代码大全');

-- 插入10种中国大学学习类图书，每种30本
INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '高等数学（上册）', 0.008, 30, '大学数学基础课程，涵盖微积分、极限、导数等内容', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '高等数学（上册）');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '线性代数', 0.007, 30, '大学数学核心课程，讲解矩阵、向量空间、线性变换等', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '线性代数');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '概率论与数理统计', 0.009, 30, '统计学基础教材，介绍概率论和统计推断方法', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '概率论与数理统计');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '大学物理（力学篇）', 0.01, 30, '大学物理基础课程，讲解经典力学和运动学原理', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '大学物理（力学篇）');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '大学英语综合教程1', 0.006, 30, '大学英语必修教材，提升英语听说读写综合能力', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '大学英语综合教程1');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '马克思主义基本原理', 0.005, 30, '思政必修课程，系统学习马克思主义基本理论', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '马克思主义基本原理');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '中国近现代史纲要', 0.005, 30, '历史必修课程，了解中国近现代历史发展脉络', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '中国近现代史纲要');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '毛泽东思想和中国特色社会主义理论', 0.006, 30, '思政核心课程，学习中国特色社会主义理论体系', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '毛泽东思想和中国特色社会主义理论');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '大学生心理健康教育', 0.004, 30, '心理健康必修课，帮助大学生建立健康心理状态', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '大学生心理健康教育');

INSERT INTO book (title, price, stock, description, seller_id, seller_address, status) 
SELECT '大学体育与健康', 0.005, 30, '体育必修课程，培养运动技能和健康生活习惯', 1, '0xf39Fd6e51aad88F6F4ce6aB8827279cffFb92266', 'active'
WHERE NOT EXISTS (SELECT 1 FROM book WHERE title = '大学体育与健康');
