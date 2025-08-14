package com.enterprise.controller;

import com.enterprise.service.DemoDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demo")
@RequiredArgsConstructor
@Slf4j
public class DemoController {
    
    private final DemoDataService demoDataService;
    
    @PostMapping("/generate-burst")
    public ResponseEntity<String> generateBurstEvents() {
        try {
            demoDataService.generateBurstEvents();
            return ResponseEntity.ok("Burst events generated successfully. Check Kibana for real-time data!");
        } catch (Exception e) {
            log.error("Error generating burst events", e);
            return ResponseEntity.badRequest().body("Failed to generate burst events: " + e.getMessage());
        }
    }
    
    @PostMapping("/simulate-error")
    public ResponseEntity<String> simulateError() {
        try {
            // Simulate a specific error scenario
            throw new RuntimeException("This is a simulated error for ELK demonstration purposes");
        } catch (Exception e) {
            log.error("Simulated error occurred", e);
            return ResponseEntity.ok("Error simulated and logged to ELK stack. Check Kibana for details!");
        }
    }
    
    @PostMapping("/simulate-performance-issue")
    public ResponseEntity<String> simulatePerformanceIssue() {
        try {
            long startTime = System.currentTimeMillis();
            
            // Simulate a slow operation
            Thread.sleep(3000);
            
            long duration = System.currentTimeMillis() - startTime;
            
            log.warn("Simulated performance issue: Operation took {}ms", duration);
            
            return ResponseEntity.ok("Performance issue simulated. Operation took " + duration + "ms");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return ResponseEntity.badRequest().body("Operation interrupted");
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<String> getDemoStatus() {
        return ResponseEntity.ok("""
            ELK Demo Application Status:
            
            ✅ Application is running
            ✅ ELK integration is active
            ✅ Demo data generation is scheduled
            
            Available demo endpoints:
            - POST /api/demo/generate-burst - Generate burst of events
            - POST /api/demo/simulate-error - Simulate an error
            - POST /api/demo/simulate-performance-issue - Simulate performance issue
            
            Check Kibana at http://localhost:5601 for real-time dashboards!
            """);
    }
}
