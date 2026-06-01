package com.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局异常处理器
 * 捕获限流抛出的异常，返回 429 Too Many Requests
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理限流异常
     * 返回 429 Too Many Requests
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRateLimitException(RuntimeException ex) {
        // 判断是否为限流异常
        if (ex.getMessage() != null && 
           (ex.getMessage().contains("频繁") || 
            ex.getMessage().contains("限流"))) {
            
            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("code", 429);
            body.put("message", ex.getMessage());
            body.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(body);
        }
        
        // 其他 RuntimeException 返回 500
        Map<String, Object> body = new HashMap<>();
        body.put("success", false);
        body.put("code", 500);
        body.put("message", ex.getMessage());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(body);
    }
}