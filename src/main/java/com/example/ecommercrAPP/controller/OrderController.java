package com.example.ecommercrAPP.controller;

import com.example.ecommercrAPP.model.Order;
import com.example.ecommercrAPP.model.User;
import com.example.ecommercrAPP.repository.OrderRepository;
import com.example.ecommercrAPP.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.stream.Stream;
import java.util.List;

@Controller
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    // User order history
    @GetMapping("/orders")
    public String viewOrderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
//        if (userDetails == null) return "redirect:/login";

      String email = userDetails.getUsername();
      User user = userRepository.findByEmail(email);
//        System.out.println(email+" "+user.getUsername());
////        if (user.getUsername().length()==0) return "redirect:/login";

        List<Order> orders = orderRepository.findByUser(user);

        model.addAttribute("orders", orders);
        return "order_history";
    }

    // Admin - all orders
    @GetMapping("/admin/orders")
    public String viewAllOrders(Model model) {
        List<Order> allOrders = orderRepository.findAll();
        double totalRevenue = allOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
        model.addAttribute("totalRevenue",totalRevenue);
        model.addAttribute("orders", allOrders);

        return "admin_orders";
    }
}