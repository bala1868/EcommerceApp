package com.example.ecommercrAPP.controller;

import com.example.ecommercrAPP.model.User;
import com.example.ecommercrAPP.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        if (userService.registerUser(user)) {
            return "redirect:/login";
        } else {
            model.addAttribute("error", "Email or Username already exists");
            return "register";
        }
    }

    @GetMapping("/login")
    public String loginPage(HttpServletRequest request, Model model) {
        String error = request.getParameter("error");
        String logout = request.getParameter("logout");
        
        if (error != null) {
            logger.error("Login failed - authentication error occurred");
            model.addAttribute("error", "Invalid username or password!");
        }
        
        if (logout != null) {
            logger.info("User logged out successfully");
            model.addAttribute("message", "You have been logged out successfully.");
        }
        
        return "login";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/products";
    }
}
