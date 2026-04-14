package com.example.sqli.repository;

import com.example.sqli.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * SECURE: JPA Repository — all queries are parameterized by default.
 * Spring Data JPA uses PreparedStatements under the hood,
 * making SQL injection impossible through this interface.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Safe: Spring Data derived query — auto-parameterized */
    Optional<User> findByUsername(String username);

    /** Safe: Spring Data derived query — auto-parameterized */
    Optional<User> findByUsernameAndPassword(String username, String password);

    /** Safe: JPQL with named parameter binding */
    @Query("SELECT u FROM User u WHERE u.username LIKE %:keyword% OR u.email LIKE %:keyword%")
    List<User> searchByKeyword(@Param("keyword") String keyword);

    /** Safe: JPQL with named parameter binding */
    @Query("SELECT u FROM User u WHERE u.role = :role")
    List<User> findByRole(@Param("role") String role);
}
