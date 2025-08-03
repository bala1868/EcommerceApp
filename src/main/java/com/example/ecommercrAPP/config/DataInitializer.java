package com.example.ecommercrAPP.config;

import com.example.ecommercrAPP.model.User;
import com.example.ecommercrAPP.model.Product;
import com.example.ecommercrAPP.repository.UserRepository;
import com.example.ecommercrAPP.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        logger.info("=== DATA INITIALIZATION: Starting user data initialization");
        
        // Check if ADMIN user already exists
        User existingAdmin = userRepository.findByUsername("ADMIN");
        if (existingAdmin == null) {
            logger.info("=== DATA INITIALIZATION: ADMIN user not found, creating new ADMIN user");
            
            // Create ADMIN user
            User adminUser = new User();
            adminUser.setUsername("ADMIN");
            adminUser.setEmail("admin@ecommerce.com");
            adminUser.setPassword(passwordEncoder.encode("ADMIN"));
            adminUser.setRole("ADMIN");
            
            userRepository.save(adminUser);
            
            logger.info("=== DATA INITIALIZATION: ADMIN user created successfully");
            logger.info("=== DATA INITIALIZATION: Username: ADMIN");
            logger.info("=== DATA INITIALIZATION: Email: admin@ecommerce.com");
            logger.info("=== DATA INITIALIZATION: Role: ADMIN");
            logger.info("=== DATA INITIALIZATION: Password encoded with BCrypt");
        } else {
            logger.info("=== DATA INITIALIZATION: ADMIN user already exists");
            logger.info("=== DATA INITIALIZATION: Username: {}", existingAdmin.getUsername());
            logger.info("=== DATA INITIALIZATION: Email: {}", existingAdmin.getEmail());
            logger.info("=== DATA INITIALIZATION: Role: {}", existingAdmin.getRole());
        }
        
        logger.info("=== DATA INITIALIZATION: User data initialization completed");
        
        // Initialize sample products
        initializeSampleProducts();
    }
    
    private void initializeSampleProducts() {
        logger.info("=== DATA INITIALIZATION: Starting product data initialization");
        
        // Check if products already exist
        if (productRepository.count() == 0) {
            logger.info("=== DATA INITIALIZATION: No products found, creating sample products");
            
            // Create sample products
            createSampleProduct("Wireless Bluetooth Headphones",
                "Premium quality wireless headphones with noise cancellation and 30-hour battery life. Perfect for music lovers and professionals.",
                2999.99,
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop");
            
            createSampleProduct("Smart Fitness Watch",
                "Advanced fitness tracker with heart rate monitoring, GPS, and waterproof design. Track your health and fitness goals.",
                8999.99,
                "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400&h=400&fit=crop");
            
            createSampleProduct("Laptop Backpack",
                "Durable and stylish laptop backpack with multiple compartments, USB charging port, and anti-theft design.",
                1599.99,
                "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?w=400&h=400&fit=crop");
            
            createSampleProduct("Wireless Mouse",
                "Ergonomic wireless mouse with precision tracking, long battery life, and comfortable grip for all-day use.",
                899.99,
                "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?w=400&h=400&fit=crop");
            
            createSampleProduct("Smartphone Stand",
                "Adjustable aluminum smartphone stand with 360-degree rotation. Compatible with all phone sizes and tablets.",
                599.99,
                "https://images.unsplash.com/photo-1512499617640-c74ae3a79d37?w=400&h=400&fit=crop");
            
            logger.info("=== DATA INITIALIZATION: Sample products created successfully");
        } else {
            logger.info("=== DATA INITIALIZATION: Products already exist, count: {}", productRepository.count());
        }
        
        logger.info("=== DATA INITIALIZATION: Product data initialization completed");
    }
    
    private void createSampleProduct(String name, String description, double price, String imageUrl) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setImageUrl(imageUrl);
        
        Product savedProduct = productRepository.save(product);
        logger.info("=== DATA INITIALIZATION: Created product: {} (ID: {}, Price: ₹{})",
                   savedProduct.getName(), savedProduct.getId(), savedProduct.getPrice());
    }
}