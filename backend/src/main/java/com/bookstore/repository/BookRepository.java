package com.bookstore.repository;

import com.bookstore.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    
    Page<Book> findByStatusAndTitleContaining(String status, String title, Pageable pageable);
    
    Page<Book> findByStatus(String status, Pageable pageable);
    
    List<Book> findBySellerIdAndStatus(Long sellerId, String status);
}
