package com.bookstore.controller;

import com.bookstore.dto.*;
import com.bookstore.entity.User;
import com.bookstore.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @PostMapping("/register")
    public ApiResponse<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        // 不返回密码
        user.setPassword(null);
        return ApiResponse.success("注册成功", user);
    }
    
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return ApiResponse.success("登录成功", response);
    }
    
    @GetMapping("/info")
    public ApiResponse<User> getUserInfo(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.getUserInfo(username);
        // 不返回密码
        user.setPassword(null);
        return ApiResponse.success(user);
    }
    
    @PutMapping("/wallet")
    public ApiResponse<Void> updateWallet(Authentication authentication, 
                                          @Valid @RequestBody WalletRequest request) {
        String username = authentication.getName();
        userService.updateWalletAddress(username, request);
        return ApiResponse.success("更新成功", null);
    }
}
