package com.example.ecommercrAPP.controller;

import com.example.ecommercrAPP.model.Order;
import com.example.ecommercrAPP.model.OrderItem;
import com.example.ecommercrAPP.model.User;
import com.example.ecommercrAPP.repository.OrderRepository;
import com.example.ecommercrAPP.repository.ProductRepository;
import com.example.ecommercrAPP.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Controller
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired private ProductRepository productRepo;
    @Autowired private OrderRepository orderRepo;
    @Autowired private UserRepository userRepo;
    @Autowired private BCryptPasswordEncoder passwordEncoder;

    @GetMapping("/admin/users")
    public String viewUsers(Model model) {
        model.addAttribute("users", userRepo.findAll());
        return "admin_users";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("productCount", productRepo.count());
        model.addAttribute("orderCount", orderRepo.count());
        model.addAttribute("userCount", userRepo.count());
        return "admin_dashboard";
    }

    @GetMapping("/admin/create-admin")
    public String showCreateAdminForm(Model model) {
        logger.info("=== ADMIN DEBUG: Accessing create admin form");
        model.addAttribute("user", new User());
        return "admin_create_admin";
    }

    @PostMapping("/admin/create-admin")
    public String createAdmin(@ModelAttribute("user") User user,
                             RedirectAttributes redirectAttributes,
                             Model model) {
        logger.info("=== ADMIN DEBUG: Attempting to create new admin user");
        logger.info("=== ADMIN DEBUG: Username: {}", user.getUsername());
        logger.info("=== ADMIN DEBUG: Email: {}", user.getEmail());

        try {
            // Check if username already exists
            User existingUserByUsername = userRepo.findByUsername(user.getUsername());
            if (existingUserByUsername != null) {
                logger.warn("=== ADMIN DEBUG: Username already exists: {}", user.getUsername());
                model.addAttribute("error", "Username already exists!");
                return "admin_create_admin";
            }

            // Check if email already exiyts
            User existingUserByEmail = userRepo.findByEmail(user.getEmail());
            if (existingUserByEmail != null) {
                logger.warn("=== ADMIN DEBUG: Email already exists: {}", user.getEmail());
                model.addAttribute("error", "Email already exists!");
                return "admin_create_admin";
            }

            // Create new admin user
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setRole("ADMIN");
            
            User savedUser = userRepo.save(user);
            
            logger.info("=== ADMIN DEBUG: New admin user created successfully");
            logger.info("=== ADMIN DEBUG: User ID: {}", savedUser.getId());
            logger.info("=== ADMIN DEBUG: Username: {}", savedUser.getUsername());
            logger.info("=== ADMIN DEBUG: Email: {}", savedUser.getEmail());
            logger.info("=== ADMIN DEBUG: Role: {}", savedUser.getRole());

            redirectAttributes.addFlashAttribute("success",
                "Admin user '" + user.getUsername() + "' created successfully!");
            return "redirect:/admin/users";

        } catch (Exception e) {
            logger.error("=== ADMIN DEBUG: Error creating admin user: {}", e.getMessage(), e);
            model.addAttribute("error", "Error creating admin user: " + e.getMessage());
            return "admin_create_admin";
        }
    }
}