package com.bookstore.controller;

import com.bookstore.dto.ApiResponse;
import com.bookstore.dto.BookRequest;
import com.bookstore.entity.Book;
import com.bookstore.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/book")
public class BookController {
    
    @Autowired
    private BookService bookService;
    
    @GetMapping("/list")
    public ApiResponse<Map<String, Object>> getBookList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        Map<String, Object> result = bookService.getBookList(page, size, keyword);
        return ApiResponse.success(result);
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Book> getBookById(@PathVariable Long id) {
        Book book = bookService.getBookById(id);
        return ApiResponse.success(book);
    }
    
    @PostMapping("/create")
    public ApiResponse<Book> createBook(Authentication authentication, 
                                        @Valid @RequestBody BookRequest request) {
        String username = authentication.getName();
        Book book = bookService.createBook(username, request);
        return ApiResponse.success("发布成功", book);
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Void> updateBook(Authentication authentication,
                                        @PathVariable Long id,
                                        @Valid @RequestBody BookRequest request) {
        String username = authentication.getName();
        bookService.updateBook(username, id, request);
        return ApiResponse.success("更新成功", null);
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteBook(Authentication authentication, @PathVariable Long id) {
        String username = authentication.getName();
        bookService.deleteBook(username, id);
        return ApiResponse.success("下架成功", null);
    }
    
    @GetMapping("/my-books")
    public ApiResponse<List<Book>> getMyBooks(Authentication authentication) {
        String username = authentication.getName();
        List<Book> books = bookService.getMyBooks(username);
        return ApiResponse.success(books);
    }
}
