package com.bookstore.service;

import com.bookstore.dto.BookRequest;
import com.bookstore.entity.Book;
import com.bookstore.entity.User;
import com.bookstore.exception.BusinessException;
import com.bookstore.repository.BookRepository;
import com.bookstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BookService {
    
    @Autowired
    private BookRepository bookRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Map<String, Object> getBookList(int page, int size, String keyword) {
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        
        Page<Book> bookPage;
        if (StringUtils.hasText(keyword)) {
            bookPage = bookRepository.findByStatusAndTitleContaining("active", keyword, pageable);
        } else {
            bookPage = bookRepository.findByStatus("active", pageable);
        }
        
        // 填充卖家名称
        bookPage.getContent().forEach(book -> {
            userRepository.findById(book.getSellerId()).ifPresent(user -> {
                book.setSellerName(user.getUsername());
            });
        });
        
        Map<String, Object> result = new HashMap<>();
        result.put("total", bookPage.getTotalElements());
        result.put("list", bookPage.getContent());
        return result;
    }
    
    public Book getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("图书不存在"));
        
        // 填充卖家名称
        userRepository.findById(book.getSellerId()).ifPresent(user -> {
            book.setSellerName(user.getUsername());
        });
        
        return book;
    }
    
    @Transactional
    public Book createBook(String username, BookRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setPrice(request.getPrice());
        book.setStock(request.getStock());
        book.setDescription(request.getDescription());
        book.setSellerId(user.getId());
        book.setSellerAddress(request.getSellerAddress());
        book.setStatus("active");
        
        return bookRepository.save(book);
    }
    
    @Transactional
    public void updateBook(String username, Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("图书不存在"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查是否是卖家本人 - 无论管理员还是普通用户，都只能修改自己上架的图书
        if (!book.getSellerId().equals(user.getId())) {
            throw new BusinessException("只能修改自己发布的图书");
        }
        
        // 只允许修改价格和数量
        if (request.getPrice() != null) {
            book.setPrice(request.getPrice());
        }
        if (request.getStock() != null) {
            book.setStock(request.getStock());
            // 如果库存从0变为大于0，恢复状态为active
            if (book.getStock() > 0 && "sold_out".equals(book.getStatus())) {
                book.setStatus("active");
            }
        }
        if (StringUtils.hasText(request.getDescription())) {
            book.setDescription(request.getDescription());
        }
        
        bookRepository.save(book);
    }
    
    @Transactional
    public void deleteBook(String username, Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BusinessException("图书不存在"));
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        // 检查是否是卖家本人
        if (!book.getSellerId().equals(user.getId())) {
            throw new BusinessException("只能下架自己发布的图书");
        }
        
        book.setStatus("removed");
        bookRepository.save(book);
    }
    
    public List<Book> getMyBooks(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        
        return bookRepository.findBySellerIdAndStatus(user.getId(), "active");
    }
    
    @Transactional
    public void decreaseStock(Long bookId, Integer quantity) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BusinessException("图书不存在"));
        
        // 设置默认数量为1
        if (quantity == null || quantity <= 0) {
            quantity = 1;
        }
        
        // 检查库存是否足够
        if (book.getStock() < quantity) {
            throw new BusinessException("库存不足，当前库存：" + book.getStock() + " 本");
        }
        
        // 扣减库存
        book.setStock(book.getStock() - quantity);
        
        // 如果库存为0，更新状态为售罄
        if (book.getStock() == 0) {
            book.setStatus("sold_out");
        }
        
        bookRepository.save(book);
    }
    
    // 保留旧方法以兼容（减少1本）
    @Transactional
    public void decreaseStock(Long bookId) {
        decreaseStock(bookId, 1);
    }
}
