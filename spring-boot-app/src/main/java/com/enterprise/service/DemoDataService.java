package com.enterprise.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemoDataService {
    
    private final ElkLoggingService elkLoggingService;
    private final Random random = new Random();
    
    // Simulate various business events and errors every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void generateDemoEvents() {
        try {
            // Simulate random business events
            simulateBusinessEvents();
            
            // Simulate random errors
            simulateRandomErrors();
            
            // Simulate performance issues
            simulatePerformanceIssues();
            
        } catch (Exception e) {
            log.error("Error generating demo events", e);
        }
    }
    
    private void simulateBusinessEvents() {
        String[] eventTypes = {"product_viewed", "order_created", "customer_login", "payment_processed"};
        String[] customers = {"CUST-001", "CUST-002", "CUST-003", "CUST-004", "CUST-005", "CUST-006", "CUST-007", "CUST-008", "CUST-009", "CUST-010"};
        String[] products = {"PROD-001", "PROD-002", "PROD-003", "PROD-004", "PROD-005", "PROD-006", "PROD-007", "PROD-008", "PROD-009", "PROD-010"};
        String[] categories = {"Electronics", "Clothing", "Books", "Home & Garden", "Sports", "Automotive", "Health & Beauty", "Toys & Games"};
        
        String eventType = eventTypes[random.nextInt(eventTypes.length)];
        
        switch (eventType) {
            case "product_viewed":
                elkLoggingService.logBusinessEvent("product_viewed", 
                    java.util.Map.of(
                        "product_id", products[random.nextInt(products.length)],
                        "customer_id", customers[random.nextInt(customers.length)],
                        "view_duration", random.nextInt(300) + 10,
                        "category", categories[random.nextInt(categories.length)],
                        "device_type", random.nextBoolean() ? "Mobile" : "Desktop",
                        "referrer", random.nextBoolean() ? "Search Engine" : "Direct"
                    )
                );
                break;
                
            case "order_created":
                elkLoggingService.logBusinessEvent("order_created", 
                    java.util.Map.of(
                        "order_id", "ORD-" + System.currentTimeMillis(),
                        "customer_id", customers[random.nextInt(customers.length)],
                        "total_amount", random.nextDouble() * 1000 + 50,
                        "item_count", random.nextInt(5) + 1,
                        "shipping_method", random.nextBoolean() ? "Standard" : "Express",
                        "payment_method", random.nextBoolean() ? "Credit Card" : "PayPal"
                    )
                );
                break;
                
            case "customer_login":
                elkLoggingService.logBusinessEvent("customer_login", 
                    java.util.Map.of(
                        "customer_id", customers[random.nextInt(customers.length)],
                        "login_time", System.currentTimeMillis(),
                        "ip_address", "192.168.1." + random.nextInt(255),
                        "user_agent", random.nextBoolean() ? "Chrome" : "Safari",
                        "login_successful", random.nextBoolean()
                    )
                );
                break;
                
            case "payment_processed":
                elkLoggingService.logBusinessEvent("payment_processed", 
                    java.util.Map.of(
                        "order_id", "ORD-" + System.currentTimeMillis(),
                        "payment_method", random.nextBoolean() ? "Credit Card" : "PayPal",
                        "amount", random.nextDouble() * 500 + 25,
                        "status", random.nextBoolean() ? "success" : "pending",
                        "processing_time", random.nextInt(2000) + 100,
                        "currency", "USD"
                    )
                );
                break;
        }
        
        log.info("Generated demo business event: {}", eventType);
    }
    
    private void simulateRandomErrors() {
        String[] errorTypes = {"DATABASE_CONNECTION_ERROR", "EXTERNAL_API_TIMEOUT", "VALIDATION_ERROR", "AUTHENTICATION_FAILED"};
        String[] errorMessages = {
            "Database connection timeout after 30 seconds",
            "External API call failed with 500 status",
            "Invalid input data provided",
            "User authentication failed due to expired token"
        };
        
        if (random.nextDouble() < 0.3) { // 30% chance of error
            String errorType = errorTypes[random.nextInt(errorTypes.length)];
            String errorMessage = errorMessages[random.nextInt(errorMessages.length)];
            
            elkLoggingService.logError(errorType, errorMessage, 
                new RuntimeException(errorMessage));
            
            log.warn("Generated demo error: {}", errorType);
        }
    }
    
    private void simulatePerformanceIssues() {
        if (random.nextDouble() < 0.2) { // 20% chance of performance issue
            long startTime = System.currentTimeMillis();
            
            // Simulate slow operation
            try {
                Thread.sleep(random.nextInt(2000) + 500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            long duration = System.currentTimeMillis() - startTime;
            
            if (duration > 1000) {
                elkLoggingService.logApplicationLog("WARN", 
                    "Slow operation detected: " + duration + "ms", 
                    "DemoDataService");
                
                log.warn("Slow operation detected: {}ms", duration);
            }
        }
    }
    
    // Generate a burst of events for demonstration
    public void generateBurstEvents() {
        log.info("Generating burst of demo events for ELK demonstration");
        
        for (int i = 0; i < 20; i++) {
            simulateBusinessEvents();
            simulateRandomErrors();
            simulatePerformanceIssues();
            
            try {
                Thread.sleep(100); // Small delay between events
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        
        log.info("Completed burst event generation");
    }
}
