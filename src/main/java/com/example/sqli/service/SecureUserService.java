package com.example.sqli.service;

import com.example.sqli.model.User;
import com.example.sqli.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * SECURE SERVICE: Uses parameterized JPA queries.
 */
@Service
public class SecureUserService {

    private final UserRepository userRepository;

    public SecureUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean login(String username, String password) {
        return userRepository.findByUsernameAndPassword(username, password).isPresent();
    }

    public List<User> searchUsersByEmail(String email) {
        return userRepository.searchByKeyword(email);
    }

    public void updateProfile(String username, String newEmail) {
        userRepository.findByUsername(username).ifPresent(user -> {
            user.setEmail(newEmail);
            userRepository.save(user);
        });
    }

    public User getUserById(String id) {
        try {
            return userRepository.findById(Long.parseLong(id)).orElse(null);
        } catch (NumberFormatException e) {
            // Protects against non-numeric payloads like '1 OR 1=1'
            return null;
        }
    }
}
