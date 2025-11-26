package com.bookstore.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OrderRequest {
    
    @NotNull(message = "图书ID不能为空")
    private Long bookId;
    
    @NotNull(message = "购买数量不能为空")
    private Integer quantity;
    
    @NotBlank(message = "交易哈希不能为空")
    private String txHash;
}
