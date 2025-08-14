package com.enterprise.service;

import com.enterprise.domain.Order;
import com.enterprise.domain.OrderItem;
import com.enterprise.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ElkLoggingService elkLoggingService;
    
    @Transactional
    public Order createOrder(Order order) {
        try {
            // Calculate total amount
            BigDecimal total = order.getItems().stream()
                    .map(OrderItem::getTotalPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            order.setTotalAmount(total);
            
            Order savedOrder = orderRepository.save(order);
            
            // Log business event to ELK
            elkLoggingService.logBusinessEvent("order_created", Map.of(
                "order_id", savedOrder.getId(),
                "customer_id", savedOrder.getCustomerId(),
                "total_amount", savedOrder.getTotalAmount(),
                "item_count", savedOrder.getItems().size(),
                "items", savedOrder.getItems().stream()
                    .map(item -> Map.of(
                        "product_id", item.getProductId(),
                        "quantity", item.getQuantity(),
                        "unit_price", item.getUnitPrice()
                    ))
                    .collect(Collectors.toList())
            ));
            
            log.info("Order created successfully: Order ID: {}, Customer: {}, Total: {}", 
                    savedOrder.getId(), savedOrder.getCustomerId(), savedOrder.getTotalAmount());
            
            return savedOrder;
            
        } catch (Exception e) {
            log.error("Error creating order for customer: {}", order.getCustomerId(), e);
            elkLoggingService.logError("ORDER_CREATION_ERROR", e.getMessage(), e);
            throw new RuntimeException("Failed to create order", e);
        }
    }
    
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    
    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
    
    public List<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }
    
    public Map<String, Object> getOrderAnalytics() {
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        
        Map<String, Object> analytics = Map.of(
            "total_orders", orderRepository.countOrdersSince(lastWeek),
            "total_revenue", orderRepository.getTotalRevenueSince(lastWeek),
            "average_order_value", orderRepository.getAverageOrderValueSince(lastWeek),
            "top_customers", orderRepository.getTopCustomers(),
            "daily_stats", orderRepository.getDailyOrderStats(lastWeek)
        );
        
        // Log analytics to ELK
        elkLoggingService.logBusinessEvent("analytics_generated", Map.of(
            "analytics_type", "order_analytics",
            "period", "last_week",
            "data", analytics
        ));
        
        return analytics;
    }
    
    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        try {
            Order order = getOrderById(orderId);
            order.setStatus(status);
            Order updatedOrder = orderRepository.save(order);
            
            // Log status change
            elkLoggingService.logBusinessEvent("order_status_changed", Map.of(
                "order_id", orderId,
                "old_status", order.getStatus(),
                "new_status", status
            ));
            
            log.info("Order status updated: Order ID: {}, New Status: {}", orderId, status);
            return updatedOrder;
            
        } catch (Exception e) {
            log.error("Error updating order status for order: {}", orderId, e);
            elkLoggingService.logError("ORDER_STATUS_UPDATE_ERROR", e.getMessage(), e);
            throw new RuntimeException("Failed to update order status", e);
        }
    }
}
