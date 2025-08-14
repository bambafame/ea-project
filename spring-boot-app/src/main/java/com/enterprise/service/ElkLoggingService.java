package com.enterprise.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElkLoggingService {
    
    @Value("${elk.logstash.host:localhost}")
    private String logstashHost;
    
    @Value("${elk.logstash.port:5000}")
    private int logstashPort;
    
    private final ObjectMapper objectMapper;
    
    public void logBusinessEvent(String eventType, Map<String, Object> data) {
        try {
            Map<String, Object> event = Map.of(
                "type", "business_event",
                "event_type", eventType,
                "timestamp", LocalDateTime.now().toString(),
                "data", data
            );
            
            sendToLogstash(event);
            log.info("Business event logged to ELK: {}", eventType);
            
        } catch (Exception e) {
            log.error("Failed to log business event to ELK: {}", eventType, e);
        }
    }
    
    public void logError(String errorType, String message, Throwable throwable) {
        try {
            Map<String, Object> error = Map.of(
                "type", "application_log",
                "level", "ERROR",
                "error_type", errorType,
                "message", message,
                "exception", throwable.getClass().getSimpleName(),
                "stack_trace", getStackTrace(throwable),
                "timestamp", LocalDateTime.now().toString()
            );
            
            sendToLogstash(error);
            log.info("Error logged to ELK: {}", errorType);
            
        } catch (Exception e) {
            log.error("Failed to log error to ELK: {}", errorType, e);
        }
    }
    
    public void logApplicationLog(String level, String message, String logger) {
        try {
            Map<String, Object> logEntry = Map.of(
                "type", "application_log",
                "level", level,
                "message", message,
                "logger", logger,
                "timestamp", LocalDateTime.now().toString()
            );
            
            sendToLogstash(logEntry);
            
        } catch (Exception e) {
            log.error("Failed to log application log to ELK", e);
        }
    }
    
    private void sendToLogstash(Map<String, Object> data) throws IOException {
        try (Socket socket = new Socket(logstashHost, logstashPort)) {
            String jsonData = objectMapper.writeValueAsString(data) + "\n";
            socket.getOutputStream().write(jsonData.getBytes());
            socket.getOutputStream().flush();
        }
    }
    
    private String getStackTrace(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        for (StackTraceElement element : throwable.getStackTrace()) {
            sb.append(element.toString()).append("\n");
        }
        return sb.toString();
    }
}
