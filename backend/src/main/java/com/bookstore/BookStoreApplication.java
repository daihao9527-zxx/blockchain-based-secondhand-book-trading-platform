package com.bookstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookStoreApplication {
    public static void main(String[] args) {
        SpringApplication.run(BookStoreApplication.class, args);
        System.out.println("===========================================");
        System.out.println("二手图书交易平台后端启动成功！");
        System.out.println("访问地址: http://localhost:8080");
        System.out.println("===========================================");
    }
}
