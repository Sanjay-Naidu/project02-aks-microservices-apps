package com.sanjaynaidu.inventory.repository;

import com.sanjaynaidu.inventory.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
