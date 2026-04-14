package com.example.sqli.repository;

import com.example.sqli.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * SECURE: JPA Repository for Products — parameterized by default.
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Safe: derived query */
    List<Product> findByCategory(String category);

    /** Safe: JPQL with named parameter */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword%")
    List<Product> searchByName(@Param("keyword") String keyword);
}
