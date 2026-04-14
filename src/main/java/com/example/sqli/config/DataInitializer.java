package com.example.sqli.config;

import com.example.sqli.model.Product;
import com.example.sqli.model.User;
import com.example.sqli.repository.ProductRepository;
import com.example.sqli.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, ProductRepository productRepository) {
        return args -> {
            userRepository.saveAll(List.of(
                    new User("admin", "admin123!@#", "admin@superbank.com", "ADMIN", "1111-2222-3333-4444", "000-11-2222"),
                    new User("alice", "password", "alice@example.com", "USER", "5555-6666-7777-8888", "333-44-5555"),
                    new User("bob", "password", "bob@example.com", "USER", "9999-0000-1111-2222", "666-77-8888")
            ));

            productRepository.saveAll(List.of(
                    new Product("Laptop", "High end gaming laptop", 1500.0, "Electronics"),
                    new Product("Smartphone", "Latest model smartphone", 800.0, "Electronics"),
                    new Product("Desk", "Ergonomic standing desk", 350.0, "Furniture"),
                    new Product("Chair", "Comfortable office chair", 150.0, "Furniture")
            ));
            
            System.out.println("Mock Data Initialized (Users and Products)!");
        };
    }
}
