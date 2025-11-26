package com.bookstore.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "book")
public class Book {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 200)
    private String title;
    
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer stock = 0;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;
    
    @Column(name = "seller_address", nullable = false, length = 42)
    private String sellerAddress;
    
    @Column(length = 20)
    private String status = "active";  // active, sold_out, removed
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @CreationTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Transient
    private String sellerName;  // 用于返回给前端
}
