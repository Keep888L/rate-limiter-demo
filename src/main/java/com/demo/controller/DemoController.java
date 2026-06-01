package com.demo.controller;

import com.github.zzb.ratelimiter.RateLimit;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * Demo Controller - 展示 @RateLimit 注解的各种用法
 */
@RestController
@RequestMapping("/api")
public class DemoController {
    
    /**
     * 示例 1：最基础用法
     * 每秒最多 5 次请求
     */
    @GetMapping("/basic")
    @RateLimit(limit = 5, window = 1)
    public Map<String, Object> basicLimiter() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "基本限流示例");
        result.put("timestamp", System.currentTimeMillis());
        return result;
    }
    
    /**
     * 示例 2：令牌桶算法（允许突发）
     * 每秒 10 个令牌，允许突发流量
     */
    @GetMapping("/token-bucket")
    @RateLimit(
        algorithm = RateLimit.Algorithm.TOKEN_BUCKET,
        limit = 10,
        window = 1,
        message = "令牌桶限流：每秒最多10次请求"
    )
    public Map<String, Object> tokenBucket() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("algorithm", "Token Bucket");
        result.put("description", "允许突发流量，适合秒杀场景");
        return result;
    }
    
    /**
     * 示例 3：滑动窗口（精确控制）
     * 60 秒内最多 30 次
     */
    @GetMapping("/sliding-window")
    @RateLimit(
        algorithm = RateLimit.Algorithm.SLIDING_WINDOW,
        limit = 30,
        window = 60,
        message = "滑动窗口限流：60秒内最多30次"
    )
    public Map<String, Object> slidingWindow() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("algorithm", "Sliding Window");
        result.put("description", "精确控制，无边界突发问题");
        return result;
    }
    
    /**
     * 示例 4：固定窗口（简单高效）
     * 60 秒内最多 20 次
     */
    @GetMapping("/fixed-window")
    @RateLimit(
        algorithm = RateLimit.Algorithm.FIXED_WINDOW,
        limit = 20,
        window = 60,
        message = "固定窗口限流：60秒内最多20次"
    )
    public Map<String, Object> fixedWindow() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("algorithm", "Fixed Window");
        result.put("description", "实现简单，但有边界突发问题");
        return result;
    }
    
    /**
     * 示例 5：登录接口限流（防暴力破解）
     * 10 分钟内最多 5 次登录尝试
     */
    @PostMapping("/login")
    @RateLimit(
        name = "login-limiter",
        limit = 5,
        window = 600,  // 10 分钟 = 600 秒
        message = "登录尝试过于频繁，请 10 分钟后再试"
    )
    public Map<String, Object> login(@RequestBody Map<String, String> req) {
        Map<String, Object> result = new HashMap<>();
        
        String username = req.get("username");
        String password = req.get("password");
        
        // 模拟登录逻辑
        if ("admin".equals(username) && "123456".equals(password)) {
            result.put("success", true);
            result.put("token", "mock-jwt-token-12345");
        } else {
            result.put("success", false);
            result.put("message", "用户名或密码错误");
        }
        
        return result;
    }
    
    /**
     * 示例 6：基于 IP 的限流（配合 Request 获取真实 IP）
     * 每分钟最多 60 次请求
     */
    @GetMapping("/ip-based")
    @RateLimit(limit = 60, window = 60)
    public Map<String, Object> ipBasedLimiter(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("yourIp", getClientIp(request));
        result.put("message", "基于 IP 的限流示例");
        return result;
    }
    
    /**
     * 获取客户端真实 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}