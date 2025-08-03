package com.example.ecommercrAPP.controller;

import com.example.ecommercrAPP.model.*;
import com.example.ecommercrAPP.repository.OrderRepository;
import com.example.ecommercrAPP.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Controller
public class CheckoutController {
@Autowired UserRepository userRepository;
@Autowired
    OrderRepository orderRepository;
    @GetMapping("/checkout")
    public String showCheckoutPage(HttpSession session, Model model) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("cartItems", cart);
        model.addAttribute("orderForm", new OrderForm());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@ModelAttribute OrderForm orderForm,
                             HttpSession session,
                             Principal principal,
                             Model model) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        Order order = new Order();
        order.setFullName(orderForm.getFullName());
        order.setStreet(orderForm.getStreet());
        order.setCity(orderForm.getCity());
        order.setPostalCode(orderForm.getPostalCode());
        order.setPaymentMethod(orderForm.getPaymentMethod());
        order.setOrderTime(LocalDateTime.now());

        if (principal != null) {
            String email = principal.getName(); // Spring Security provides username (email)
           // UserRepository userRepository;
            User user = userRepository.findByEmail(email);
            order.setUser(user);
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(cartItem.getProduct());
            item.setQuantity(cartItem.getQuantity());
            item.setPrice(cartItem.getProduct().getPrice());
            orderItems.add(item);
        }

        order.setItems(orderItems);
        orderRepository.save(order); // Saves order and its items

        session.removeAttribute("cart");
        model.addAttribute("message", "Order placed successfully!");
        return "order_success";
    }

}