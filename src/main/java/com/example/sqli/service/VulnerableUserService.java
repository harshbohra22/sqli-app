package com.example.sqli.service;

import com.example.sqli.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * VULNERABLE SERVICE: Demonstrates classic SQL Injection flaws
 * by concatenating strings directly into SQL queries.
 */
@Service
public class VulnerableUserService {

    private final JdbcTemplate jdbcTemplate;

    public VulnerableUserService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * VULNERABILITY 1: Authentication Bypass (Boolean-based SQLi)
     * Payload: admin' OR '1'='1
     * Query becomes: SELECT * FROM users WHERE username = 'admin' OR '1'='1' AND password = '...'
     */
    public boolean login(String username, String password) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = '" + username + "' AND password = '" + password + "'";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * VULNERABILITY 2: Error-Based SQLi and Data Extraction
     * Payload: test'; DROP TABLE users; --
     * Payload: admin' UNION SELECT id, username, password, email, role, null as credit_card, null as ssn FROM users WHERE '1'='1
     */
    public List<User> searchUsersByEmail(String email) {
        // Warning: Direct concatenation
        String sql = "SELECT * FROM users WHERE email LIKE '%" + email + "%'";

        return jdbcTemplate.query(sql, this::mapRowToUser);
    }

    /**
     * VULNERABILITY 3: Second-Order SQLi (Step 1 - Insert)
     * Simulating a profile update where name contains malicious payload (e.g., admin')
     * which gets inserted safely or with slight escaping.
     * For demo purposes, we do raw insert.
     */
    public void updateProfile(String username, String newEmail) {
        // Direct update - if newEmail has payload, it gets stored or executed.
        String sql = "UPDATE users SET email = '" + newEmail + "' WHERE username = '" + username + "'";
        jdbcTemplate.update(sql);
    }

    /**
     * Retrieve by ID - VULNERABLE to Blind SQLi if error suppressed, or Error-based if shown.
     * Payload: 1 OR 1=1
     */
    public User getUserById(String id) {
        String sql = "SELECT * FROM users WHERE id = " + id; // No quotes around id!
        try {
            return jdbcTemplate.queryForObject(sql, this::mapRowToUser);
        } catch (Exception e) {
            return null; // Suppresses error, good for Blind SQLi demo
        }
    }

    private User mapRowToUser(ResultSet rs, int rowNum) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password")); // Sensitive!
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        
        try {
            user.setCreditCard(rs.getString("credit_card"));
        } catch (Exception e) {
            user.setCreditCard(null);
        }
        
        try {
            user.setSsn(rs.getString("ssn"));
        } catch (Exception e) {
            user.setSsn(null);
        }
        return user;
    }
}
