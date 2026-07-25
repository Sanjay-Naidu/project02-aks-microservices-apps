package com.sanjaynaidu.inventory.controller;

import com.sanjaynaidu.inventory.model.Product;
import com.sanjaynaidu.inventory.repository.ProductRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProduct(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@Valid @RequestBody Product product) {
        product.setId(null);
        return productRepository.save(product);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @Valid @RequestBody Product update) {
        return productRepository.findById(id)
                .map(existing -> {
                    existing.setSku(update.getSku());
                    existing.setName(update.getName());
                    existing.setPrice(update.getPrice());
                    existing.setStockQuantity(update.getStockQuantity());
                    return ResponseEntity.ok(productRepository.save(existing));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        if (!productRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        productRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Called by gateway-service during checkout orchestration to reserve stock
     * before an order is created in orders-service.
     */
    @PostMapping("/{id}/reserve")
    public ResponseEntity<?> reserveStock(@PathVariable Long id, @RequestParam int quantity) {
        return productRepository.findById(id)
                .map(product -> {
                    if (product.getStockQuantity() < quantity) {
                        return ResponseEntity.status(HttpStatus.CONFLICT)
                                .body(Map.of("error", "insufficient stock", "available", product.getStockQuantity()));
                    }
                    product.setStockQuantity(product.getStockQuantity() - quantity);
                    productRepository.save(product);
                    return ResponseEntity.ok(product);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
