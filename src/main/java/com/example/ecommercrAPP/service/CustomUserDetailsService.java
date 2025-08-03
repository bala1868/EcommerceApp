package com.example.ecommercrAPP.service;
import com.example.ecommercrAPP.repository.UserRepository;
import com.example.ecommercrAPP.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailsService.class);

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        logger.info("=== AUTHENTICATION DEBUG: Attempting to load user with username/email: {}", usernameOrEmail);

        // Try to find user by email first, then by username
        User user = userRepository.findByEmail(usernameOrEmail);
        if (user == null) {
            logger.info("=== AUTHENTICATION DEBUG: User not found by email, trying username: {}", usernameOrEmail);
            user = userRepository.findByUsername(usernameOrEmail);
        }

        if (user == null) {
            logger.error("=== AUTHENTICATION DEBUG: CRITICAL - User not found with username/email: {}", usernameOrEmail);
            logger.error("=== AUTHENTICATION DEBUG: This means no user exists in database with username or email: {}", usernameOrEmail);
            throw new UsernameNotFoundException("User not found with username/email: " + usernameOrEmail);
        }

        logger.info("=== AUTHENTICATION DEBUG: User found successfully!");
        logger.info("=== AUTHENTICATION DEBUG: Username: {}", user.getUsername());
        logger.info("=== AUTHENTICATION DEBUG: Email: {}", user.getEmail());
        logger.info("=== AUTHENTICATION DEBUG: Role: {}", user.getRole());
        logger.info("=== AUTHENTICATION DEBUG: Encoded Password (first 20 chars): {}",
                   user.getPassword().length() > 20 ? user.getPassword().substring(0, 20) + "..." : user.getPassword());

        logger.info("=== AUTHENTICATION DEBUG: Creating UserDetails with username: {}", user.getUsername());
        logger.info("=== AUTHENTICATION DEBUG: Authority granted: {}", user.getRole());

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority(user.getRole()))
        );

        logger.info("=== AUTHENTICATION DEBUG: UserDetails created successfully for principal: {}", userDetails.getUsername());
        return userDetails;
    }
}