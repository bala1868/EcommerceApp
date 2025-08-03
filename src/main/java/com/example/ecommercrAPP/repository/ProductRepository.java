package com.example.ecommercrAPP.repository;

import com.example.ecommercrAPP.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}