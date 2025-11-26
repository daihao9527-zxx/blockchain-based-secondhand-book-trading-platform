package com.bookstore.service;

import com.bookstore.dto.OrderRequest;
import com.bookstore.dto.OwnedBookDTO;
import com.bookstore.entity.Book;
import com.bookstore.entity.Order;
import com.bookstore.entity.User;
import com.bookstore.exception.BusinessException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.OrderRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BookService bookService;
    
    @Transactional
    public Order createOrder(String username, OrderRequest request) {
        User buyer = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new BusinessException("图书不存在"));
        
        // 获取购买数量，如果没有指定则默认为1
        Integer quantity = request.getQuantity();
        if (quantity == null || quantity <= 0) {
            quantity = 1;
        }
        
        // 检查库存
        if (book.getStock() < quantity) {
            throw new BusinessException("图书库存不足，当前库存：" + book.getStock() + " 本");
        }
        
        // 检查是否是自己的书
        if (book.getSellerId().equals(buyer.getId())) {
            throw new BusinessException("不能购买自己的图书");
        }
        
        // 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setBookId(book.getId());
        order.setBuyerId(buyer.getId());
        order.setSellerId(book.getSellerId());
        order.setPrice(book.getPrice());
        order.setQuantity(quantity);
        order.setTxHash(request.getTxHash());
        order.setStatus("completed");  // 有交易哈希说明已完成
        
        Order savedOrder = orderRepository.save(order);
        
        // 减少库存（扣减指定数量）
        bookService.decreaseStock(book.getId(), quantity);
        
        // 填充返回信息
        savedOrder.setBookTitle(book.getTitle());
        
        return savedOrder;
    }
    
    public List<Order> getMyPurchases(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        List<Order> orders = orderRepository.findByBuyerIdOrderByCreatedAtDesc(user.getId());
        
        // 填充信息
        orders.forEach(order -> {
            bookRepository.findById(order.getBookId()).ifPresent(book -> {
                order.setBookTitle(book.getTitle());
            });
            userRepository.findById(order.getSellerId()).ifPresent(seller -> {
                order.setSellerName(seller.getUsername());
            });
        });
        
        return orders;
    }
    
    public List<Order> getMySales(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        List<Order> orders = orderRepository.findBySellerIdOrderByCreatedAtDesc(user.getId());
        
        // 填充信息
        orders.forEach(order -> {
            bookRepository.findById(order.getBookId()).ifPresent(book -> {
                order.setBookTitle(book.getTitle());
            });
            userRepository.findById(order.getBuyerId()).ifPresent(buyer -> {
                order.setBuyerName(buyer.getUsername());
            });
        });
        
        return orders;
    }
    
    public Order getOrderByNo(String orderNo) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        // 填充信息
        bookRepository.findById(order.getBookId()).ifPresent(book -> {
            order.setBookTitle(book.getTitle());
        });
        userRepository.findById(order.getBuyerId()).ifPresent(buyer -> {
            order.setBuyerName(buyer.getUsername());
        });
        userRepository.findById(order.getSellerId()).ifPresent(seller -> {
            order.setSellerName(seller.getUsername());
        });
        
        return order;
    }
    
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String random = String.valueOf((int) (Math.random() * 10000));
        return "ORD" + timestamp + random;
    }
    
    /**
     * 获取用户已拥有的图书统计
     * - admin用户：显示作为卖家上架的所有在售图书（库存就是拥有数量）
     * - 普通用户：显示通过购买获得的图书
     */
    public List<OwnedBookDTO> getOwnedBooks(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        List<OwnedBookDTO> result = new ArrayList<>();
        
        // 如果是admin用户，显示其作为卖家上架的所有图书
        if ("admin".equals(username)) {
            List<Book> adminBooks = bookRepository.findBySellerIdAndStatus(user.getId(), "active");
            for (Book book : adminBooks) {
                OwnedBookDTO dto = new OwnedBookDTO(
                    book.getId(),
                    book.getTitle(),
                    book.getDescription(),
                    book.getPrice(),
                    book.getSellerAddress(),
                    book.getStock() // admin的拥有数量就是库存数量
                );
                result.add(dto);
            }
            return result;
        }
        
        // 普通用户：统计购买的图书
        List<Order> orders = orderRepository.findByBuyerIdOrderByCreatedAtDesc(user.getId());
        
        // 按图书ID统计购买数量
        Map<Long, Integer> bookQuantityMap = new HashMap<>();
        for (Order order : orders) {
            Long bookId = order.getBookId();
            Integer quantity = order.getQuantity() != null ? order.getQuantity() : 1;
            bookQuantityMap.put(bookId, bookQuantityMap.getOrDefault(bookId, 0) + quantity);
        }
        
        // 构建返回结果
        for (Map.Entry<Long, Integer> entry : bookQuantityMap.entrySet()) {
            Long bookId = entry.getKey();
            Integer totalQuantity = entry.getValue();
            
            // 获取图书信息
            bookRepository.findById(bookId).ifPresent(book -> {
                OwnedBookDTO dto = new OwnedBookDTO(
                    book.getId(),
                    book.getTitle(),
                    book.getDescription(),
                    book.getPrice(),
                    book.getSellerAddress(),
                    totalQuantity
                );
                result.add(dto);
            });
        }
        
        return result;
    }
}
