package com.enterprise.repository;

import com.enterprise.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    List<Order> findByCustomerId(String customerId);
    
    List<Order> findByStatus(Order.OrderStatus status);
    
    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.orderDate >= :startDate")
    Long countOrdersSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate >= :startDate")
    BigDecimal getTotalRevenueSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT AVG(o.totalAmount) FROM Order o WHERE o.orderDate >= :startDate")
    BigDecimal getAverageOrderValueSince(@Param("startDate") LocalDateTime startDate);
    
    @Query("SELECT o.customerId, COUNT(o) FROM Order o GROUP BY o.customerId ORDER BY COUNT(o) DESC")
    List<Object[]> getTopCustomers();
    
    @Query("SELECT DATE(o.orderDate), COUNT(o), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.orderDate >= :startDate GROUP BY DATE(o.orderDate) ORDER BY DATE(o.orderDate)")
    List<Object[]> getDailyOrderStats(@Param("startDate") LocalDateTime startDate);
}
