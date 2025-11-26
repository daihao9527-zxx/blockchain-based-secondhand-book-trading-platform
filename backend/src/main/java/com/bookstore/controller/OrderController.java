package com.bookstore.controller;

import com.bookstore.dto.ApiResponse;
import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OwnedBookDTO;
import com.bookstore.entity.Order;
import com.bookstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @PostMapping("/create")
    public ApiResponse<Order> createOrder(Authentication authentication,
                                          @Valid @RequestBody OrderRequest request) {
        String username = authentication.getName();
        Order order = orderService.createOrder(username, request);
        return ApiResponse.success("订单创建成功", order);
    }
    
    @GetMapping("/my-purchases")
    public ApiResponse<List<Order>> getMyPurchases(Authentication authentication) {
        String username = authentication.getName();
        List<Order> orders = orderService.getMyPurchases(username);
        return ApiResponse.success(orders);
    }
    
    @GetMapping("/my-sales")
    public ApiResponse<List<Order>> getMySales(Authentication authentication) {
        String username = authentication.getName();
        List<Order> orders = orderService.getMySales(username);
        return ApiResponse.success(orders);
    }
    
    @GetMapping("/{orderNo}")
    public ApiResponse<Order> getOrderByNo(@PathVariable String orderNo) {
        Order order = orderService.getOrderByNo(orderNo);
        return ApiResponse.success(order);
    }
    
    @GetMapping("/owned-books")
    public ApiResponse<List<OwnedBookDTO>> getOwnedBooks(Authentication authentication) {
        String username = authentication.getName();
        List<OwnedBookDTO> ownedBooks = orderService.getOwnedBooks(username);
        return ApiResponse.success(ownedBooks);
    }
}
