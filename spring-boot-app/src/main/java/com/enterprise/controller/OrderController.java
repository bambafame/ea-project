package com.enterprise.controller;

import com.enterprise.domain.Order;
import com.enterprise.domain.OrderItem;
import com.enterprise.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {
    
    private final OrderService orderService;
    
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        try {
            Order createdOrder = orderService.createOrder(order);
            return ResponseEntity.ok(createdOrder);
        } catch (Exception e) {
            log.error("Error creating order", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        try {
            Order order = orderService.getOrderById(id);
            return ResponseEntity.ok(order);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable String customerId) {
        return ResponseEntity.ok(orderService.getOrdersByCustomer(customerId));
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id, 
            @RequestParam Order.OrderStatus status) {
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            log.error("Error updating order status", e);
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getOrderAnalytics() {
        return ResponseEntity.ok(orderService.getOrderAnalytics());
    }
    
    @PostMapping("/demo/generate")
    public ResponseEntity<String> generateDemoOrders() {
        try {
            // Generate demo orders for ELK demonstration
            generateDemoData();
            return ResponseEntity.ok("Demo orders generated successfully");
        } catch (Exception e) {
            log.error("Error generating demo orders", e);
            return ResponseEntity.badRequest().body("Failed to generate demo orders");
        }
    }
    
    private void generateDemoData() {
        // Generate sample orders with different scenarios for better ELK demonstration
        String[] customerIds = {"CUST-001", "CUST-002", "CUST-003", "CUST-004", "CUST-005", "CUST-006", "CUST-007", "CUST-008", "CUST-009", "CUST-010"};
        String[] productNames = {"Wireless Headphones", "Smart Watch", "Gaming Laptop", "4K TV", "Coffee Maker", "Running Shoes", "Programming Book", "Garden Tools", "Basketball", "Car Accessories"};
        
        // Create more diverse orders
        for (int i = 1; i <= 15; i++) {
            Order order = new Order();
            order.setCustomerId(customerIds[i % customerIds.length]);
            
            // Create 1-3 items per order for variety
            int itemCount = 1 + (i % 3);
            List<OrderItem> items = new ArrayList<>();
            BigDecimal totalAmount = BigDecimal.ZERO;
            
            for (int j = 0; j < itemCount; j++) {
                OrderItem item = new OrderItem();
                item.setProductId("PROD-" + String.format("%03d", (i * 2 + j) % 40 + 1));
                item.setProductName(productNames[(i + j) % productNames.length] + " " + (i + j + 1));
                item.setQuantity(1 + (i % 3)); // 1-3 quantity
                item.setUnitPrice(BigDecimal.valueOf(25 + (i * 5) + (j * 10) + (Math.random() * 100)));
                item.setOrder(order);
                
                items.add(item);
                totalAmount = totalAmount.add(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
            }
            
            order.setItems(items);
            order.setTotalAmount(totalAmount);
            orderService.createOrder(order);
        }
        
        log.info("Generated {} demo orders with diverse items for ELK demonstration", 15);
    }
}
