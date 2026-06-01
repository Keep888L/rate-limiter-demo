package com.demo;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
public class RateLimiterDemoApplicationTests {
    
    @Autowired
    private MockMvc mockMvc;
    
    /**
     * 测试基本限流功能
     */
    @Test
    public void testBasicLimiter() throws Exception {
        // 前 5 次应该成功（limit = 5）
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(MockMvcRequestBuilders.get("/api/basic"))
                    .andExpect(status().isOk());
        }
        
        // 第 6 次应该被限流（返回 500 或自定义状态码）
        // 注意：实际项目应配合全局异常处理器返回 429 Too Many Requests
        mockMvc.perform(MockMvcRequestBuilders.get("/api/basic"))
                .andExpect(status().is5xxServerError());
    }
    
    /**
     * 测试登录接口限流
     */
    @Test
    public void testLoginLimiter() throws Exception {
        String loginJson = "{\"username\":\"admin\",\"password\":\"wrong\"}";
        
        // 前 5 次应该正常返回（即使密码错误）
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(MockMvcRequestBuilders.post("/api/login")
                            .contentType("application/json")
                            .content(loginJson))
                    .andExpect(status().isOk());
        }
        
        // 第 6 次应该被限流
        mockMvc.perform(MockMvcRequestBuilders.post("/api/login")
                        .contentType("application/json")
                        .content(loginJson))
                .andExpect(status().is5xxServerError());
    }
}