package com.example.sqli.controller;

import com.example.sqli.model.Product;
import com.example.sqli.model.User;
import com.example.sqli.service.SecureProductService;
import com.example.sqli.service.SecureUserService;
import com.example.sqli.service.VulnerableProductService;
import com.example.sqli.service.VulnerableUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class SqliController {

    private final VulnerableUserService vUserService;
    private final SecureUserService sUserService;
    private final VulnerableProductService vProductService;
    private final SecureProductService sProductService;

    public SqliController(VulnerableUserService vUserService, SecureUserService sUserService,
                          VulnerableProductService vProductService, SecureProductService sProductService) {
        this.vUserService = vUserService;
        this.sUserService = sUserService;
        this.vProductService = vProductService;
        this.sProductService = sProductService;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    // 1. LOGIN BYPASS
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam(defaultValue = "false") boolean secure,
                        Model model) {
        boolean success;
        if (secure) {
            success = sUserService.login(username, password);
        } else {
            success = vUserService.login(username, password);
        }

        if (success) {
            model.addAttribute("message", "Login Successful! Welcome, " + username);
        } else {
            model.addAttribute("error", "Invalid credentials.");
        }
        return "index";
    }

    // 2. UNION & ERROR-BASED (Search products)
    @GetMapping("/products")
    public String searchProducts(@RequestParam(required = false, defaultValue = "") String keyword,
                                 @RequestParam(defaultValue = "false") boolean secure,
                                 Model model) {
        List<Product> products;
        
        try {
            if (secure) {
                products = sProductService.searchProducts(keyword);
            } else {
                products = vProductService.searchProducts(keyword);
            }
            model.addAttribute("products", products);
        } catch (Exception e) {
            model.addAttribute("error", "Database Error: " + e.getCause().getMessage());
        }
        
        return "index";
    }

    // 3. ORDER BY INJECTION
    @GetMapping("/products/sort")
    public String sortProducts(@RequestParam(defaultValue = "name") String sortBy,
                               @RequestParam(defaultValue = "false") boolean secure,
                               Model model) {
        try {
            if (secure) {
                model.addAttribute("products", sProductService.getProductsSortedBy(sortBy));
            } else {
                model.addAttribute("products", vProductService.getProductsSortedBy(sortBy));
            }
        } catch (Exception e) {
            model.addAttribute("error", "Database Error during sorting: " + e.getMessage());
        }
        return "index";
    }

    // 4. USER SEARCH (Classic Extract)
    @GetMapping("/users")
    public String searchUsers(@RequestParam(required = false, defaultValue = "") String email,
                              @RequestParam(defaultValue = "false") boolean secure,
                              Model model) {
        try {
            if (secure) {
                model.addAttribute("users", sUserService.searchUsersByEmail(email));
            } else {
                model.addAttribute("users", vUserService.searchUsersByEmail(email));
            }
        } catch (Exception e) {
            model.addAttribute("error", "Database Error: " + e.getCause().getMessage());
        }
        return "index";
    }
}
