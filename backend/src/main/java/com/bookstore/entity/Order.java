package com.bookstore.entity;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "order_table")
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "order_no", unique = true, nullable = false, length = 50)
    private String orderNo;
    
    @Column(name = "book_id", nullable = false)
    private Long bookId;
    
    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;
    
    @Column(name = "seller_id", nullable = false)
    private Long sellerId;
    
    @Column(nullable = false, precision = 10, scale = 6)
    private BigDecimal price;
    
    @Column(nullable = false)
    private Integer quantity = 1;  // 购买数量，默认为1
    
    @Column(name = "tx_hash", length = 66)
    private String txHash;
    
    @Column(length = 20)
    private String status = "pending";  // pending, completed, failed
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    @CreationTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Transient
    private String bookTitle;  // 用于返回给前端
    
    @Transient
    private String buyerName;  // 用于返回给前端
    
    @Transient
    private String sellerName;  // 用于返回给前端
}
