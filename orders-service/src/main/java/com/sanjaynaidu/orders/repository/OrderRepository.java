package com.sanjaynaidu.orders.repository;

import com.sanjaynaidu.orders.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
