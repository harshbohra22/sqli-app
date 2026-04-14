package com.example.sqli.service;

import com.example.sqli.model.Product;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * VULNERABLE SERVICE: For demonstrating UNION-based SQL injection.
 */
@Service
public class VulnerableProductService {

    private final JdbcTemplate jdbcTemplate;

    public VulnerableProductService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * VULNERABILITY: UNION-based SQLi
     * Products table has 5 columns: id, name, description, price, category
     * Users table has 7 columns: id, username, password, email, role, credit_card, ssn
     *
     * Example Payload to steal user info from product search:
     * test' UNION SELECT id, username, password, CAST(price AS DOUBLE), email FROM users --
     *
     * Actually, matching columns exactly is hard, let's use:
     * ' UNION SELECT id, username, credit_card, 0.0, password FROM users --
     */
    public List<Product> searchProducts(String keyword) {
        String sql = "SELECT * FROM products WHERE name LIKE '%" + keyword + "%' OR description LIKE '%" + keyword + "%'";
        return jdbcTemplate.query(sql, this::mapRowToProduct);
    }
    
    /**
     * VULNERABILITY: ORDER BY SQLi
     * Cannot be parameterized natively. Usually requires explicit safelisting.
     * Payload: name; DROP TABLE users; --
     * Payload for blind: CASE WHEN (SELECT SUBSTRING(password, 1, 1) FROM users WHERE username='admin')='s' THEN name ELSE price END
     */
    public List<Product> getProductsSortedBy(String sortColumn) {
        // Direct injection into ORDER BY clause
        String sql = "SELECT * FROM products ORDER BY " + sortColumn;
        return jdbcTemplate.query(sql, this::mapRowToProduct);
    }

    private Product mapRowToProduct(ResultSet rs, int rowNum) throws SQLException {
        Product p = new Product();
        p.setId(rs.getLong("id"));
        
        try { p.setName(rs.getString("name")); } catch (Exception e) {}
        try { p.setDescription(rs.getString("description")); } catch (Exception e) {}
        try { p.setPrice(rs.getDouble("price")); } catch (Exception e) {}
        try { p.setCategory(rs.getString("category")); } catch (Exception e) {}
        
        return p;
    }
}
