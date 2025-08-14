package com.enterprise.controller;

import com.enterprise.domain.Product;
import com.enterprise.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {
    
    private final ProductService productService;
    
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody Product product) {
        try {
            Product createdProduct = productService.createProduct(product);
            return ResponseEntity.ok(createdProduct);
        } catch (Exception e) {
            log.error("Error creating product", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            return ResponseEntity.ok(product);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/category/{category}")
    public ResponseEntity<List<Product>> getProductsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(productService.getProductsByCategory(category));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable Long id, @RequestBody Product productDetails) {
        try {
            Product updatedProduct = productService.updateProduct(id, productDetails);
            return ResponseEntity.ok(updatedProduct);
        } catch (Exception e) {
            log.error("Error updating product", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}/view")
    public ResponseEntity<String> recordProductView(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            productService.recordProductView(product.getProductId());
            return ResponseEntity.ok("Product view recorded");
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getProductAnalytics() {
        return ResponseEntity.ok(productService.getProductAnalytics());
    }
    
    @PostMapping("/demo/generate")
    public ResponseEntity<String> generateDemoProducts() {
        try {
            generateDemoData();
            return ResponseEntity.ok("Demo products generated successfully");
        } catch (Exception e) {
            log.error("Error generating demo products", e);
            return ResponseEntity.badRequest().body("Failed to generate demo products");
        }
    }
    
    private void generateDemoData() {
        // Generate sample products for ELK demonstration with diverse categories
        String[] categories = {"Electronics", "Clothing", "Books", "Home & Garden", "Sports", "Automotive", "Health & Beauty", "Toys & Games"};
        String[] productNames = {
            "Wireless Bluetooth Headphones", "Smart Fitness Watch", "Gaming Laptop", "4K Ultra HD TV", "Wireless Charger",
            "Cotton T-Shirt", "Denim Jeans", "Running Shoes", "Winter Jacket", "Summer Dress",
            "Programming in Java", "Data Science Handbook", "Machine Learning Guide", "Web Development", "Database Design",
            "Coffee Maker", "Garden Tool Set", "Kitchen Blender", "LED Desk Lamp", "Plant Pot",
            "Basketball", "Tennis Racket", "Yoga Mat", "Dumbbells", "Running Track",
            "Car Air Freshener", "Phone Mount", "Dash Camera", "Floor Mats", "Steering Wheel Cover",
            "Face Cream", "Hair Dryer", "Electric Toothbrush", "Makeup Set", "Perfume",
            "Board Game", "Puzzle Set", "Building Blocks", "Art Supplies", "Educational Toy"
        };
        
        // Create products with better category distribution
        for (int i = 0; i < 40; i++) {
            Product product = new Product();
            product.setProductId("PROD-" + String.format("%03d", i + 1));
            product.setName(productNames[i % productNames.length] + " " + (i + 1));
            product.setCategory(categories[i % categories.length]);
            product.setPrice(BigDecimal.valueOf(15 + (i * 8) + (Math.random() * 50)));
            product.setStockQuantity(50 + (int)(Math.random() * 100));
            product.setDescription("High-quality " + categories[i % categories.length].toLowerCase() + " product for ELK demonstration");
            product.setActive(true);
            
            productService.createProduct(product);
        }
        
        log.info("Generated {} demo products across {} categories for ELK demonstration", 40, categories.length);
    }
}
