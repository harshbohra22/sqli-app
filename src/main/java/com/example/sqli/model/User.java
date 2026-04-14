package com.example.sqli.model;

import jakarta.persistence.*;

/**
 * User entity - stored in the USERS table.
 * Used by both vulnerable (raw JDBC) and secure (JPA) code paths.
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String role;  // ADMIN, USER

    @Column(name = "credit_card")
    private String creditCard;

    @Column
    private String ssn;

    // ── Constructors ─────────────────────────────────────
    public User() {}

    public User(String username, String password, String email, String role,
                String creditCard, String ssn) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.creditCard = creditCard;
        this.ssn = ssn;
    }

    // ── Getters & Setters ────────────────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCreditCard() { return creditCard; }
    public void setCreditCard(String creditCard) { this.creditCard = creditCard; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', email='" + email +
               "', role='" + role + "'}";
    }
}
