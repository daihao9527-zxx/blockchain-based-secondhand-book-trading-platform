package com.bookstore.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private Integer code = 500;
    
    public BusinessException(String message) {
        super(message);
    }
    
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
