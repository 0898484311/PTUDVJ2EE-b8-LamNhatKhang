package com.example.boilerplate.repository;

import com.example.boilerplate.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {
    
    @Query("SELECT i FROM Item i WHERE LOWER(i.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Item> searchByName(@Param("keyword") String keyword, Pageable pageable);

    Page<Item> findByCategoryIdAndNameContainingIgnoreCase(Long categoryId, String keyword, Pageable pageable);
    
    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);
    
    Page<Item> findByNameContainingIgnoreCase(String keyword, Pageable pageable);
}
