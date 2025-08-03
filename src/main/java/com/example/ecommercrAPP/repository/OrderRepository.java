package com.example.ecommercrAPP.repository;
import com.example.ecommercrAPP.model.Order;
import com.example.ecommercrAPP.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
//    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.user ORDER BY o.orderTime DESC")
//    List<Order> findByUser(User user);

  //  List<Order> findAll(User user);

   // List<Order> findByUser(User user);
}
