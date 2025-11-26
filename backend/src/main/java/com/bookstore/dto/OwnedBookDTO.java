package com.bookstore.dto;

import java.math.BigDecimal;

public class OwnedBookDTO {
    private Long bookId;
    private String title;
    private String description;
    private BigDecimal price;
    private String sellerAddress;
    private Integer totalQuantity; // 用户购买的总数量

    public OwnedBookDTO() {
    }

    public OwnedBookDTO(Long bookId, String title, String description, BigDecimal price, 
                        String sellerAddress, Integer totalQuantity) {
        this.bookId = bookId;
        this.title = title;
        this.description = description;
        this.price = price;
        this.sellerAddress = sellerAddress;
        this.totalQuantity = totalQuantity;
    }

    // Getters and Setters
    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getSellerAddress() {
        return sellerAddress;
    }

    public void setSellerAddress(String sellerAddress) {
        this.sellerAddress = sellerAddress;
    }

    public Integer getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(Integer totalQuantity) {
        this.totalQuantity = totalQuantity;
    }
}
