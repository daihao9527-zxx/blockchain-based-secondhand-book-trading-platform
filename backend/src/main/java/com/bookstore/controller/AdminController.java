package com.bookstore.controller;

import com.bookstore.dto.ApiResponse;
import com.bookstore.util.DataResetUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    @Autowired
    private DataResetUtil dataResetUtil;
    
    /**
     * 重置数据
     * 只有admin用户可以调用
     */
    @PostMapping("/reset-data")
    public ApiResponse<String> resetData(Authentication authentication) {
        String username = authentication.getName();
        
        // 只允许admin用户重置数据
        if (!"admin".equals(username)) {
            return ApiResponse.error("只有管理员可以重置数据");
        }
        
        try {
            dataResetUtil.resetData();
            return ApiResponse.success("数据重置成功", "所有数据已重置为初始状态");
        } catch (Exception e) {
            return ApiResponse.error("数据重置失败: " + e.getMessage());
        }
    }
}
