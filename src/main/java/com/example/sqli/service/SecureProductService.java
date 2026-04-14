package com.example.sqli.service;

import com.example.sqli.model.Product;
import com.example.sqli.repository.ProductRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * SECURE SERVICE: Prevents SQLi using Spring Data JPA.
 */
@Service
public class SecureProductService {

    private final ProductRepository productRepository;
    
    // Safelist for ORDER BY
    private static final List<String> ALLOWED_SORT_COLUMNS = Arrays.asList("name", "price", "category");

    public SecureProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> searchProducts(String keyword) {
        return productRepository.searchByName(keyword);
    }

    public List<Product> getProductsSortedBy(String sortColumn) {
        // 1. Defend against ORDER BY injection by using a safelist validation!
        if (!ALLOWED_SORT_COLUMNS.contains(sortColumn)) {
            sortColumn = "name"; // Default
        }
        
        return productRepository.findAll(Sort.by(Sort.Direction.ASC, sortColumn));
    }
}
