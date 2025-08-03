package com.example.ecommercrAPP.controller;

import com.example.ecommercrAPP.model.Product;
import com.example.ecommercrAPP.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Controller

public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/products")
    public String viewProducts(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "product_list";
    }

    @GetMapping("/admin")
    public String adminProductList(Model model) {
        model.addAttribute("products", productService.getAllProducts());
        return "admin/product_admin";
    }

    @GetMapping("/admin/add")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin/product_form";
    }

    @PostMapping("/admin/save")
    public String saveProduct(@ModelAttribute("product") Product product,
                              @RequestParam("image") MultipartFile file) throws IOException {
        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            String uploadDir = "uploads/";
            File uploadPath = new File(uploadDir);
            if (!uploadPath.exists()) uploadPath.mkdirs();

            Path filePath = Paths.get(uploadDir, fileName);
            Files.write(filePath, file.getBytes());

            product.setImageUrl("/" + uploadDir + fileName);
        }
        productService.saveProduct(product);
        return "redirect:/admin";
    }

    @GetMapping("/admin/edit/{id}")
    public String editProduct(@PathVariable Long id, Model model) {
        model.addAttribute("product", productService.getProductById(id));
        return "admin/product_form";
    }

    @GetMapping("/admin/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return "redirect:/admin";
    }
}
