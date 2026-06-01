# 🎯 Rate Limiter Demo

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.oracle.com/java/)

> **演示项目**：展示 [rate-limiter-spring-boot-starter](https://github.com/Keep888L/rate-limiter-spring-boot-starter) 的实际使用效果

---

## 🚀 快速启动

### 1. 先安装 Starter 到本地 Maven 仓库

```bash
# 克隆并安装 Starter
git clone https://github.com/Keep888L/rate-limiter-spring-boot-starter.git
cd rate-limiter-spring-boot-starter
mvn clean install -DskipTests
```

### 2. 启动 Demo 项目

```bash
# 克隆 Demo 项目
git clone https://github.com/Keep888L/rate-limiter-demo.git
cd rate-limiter-demo

# 启动应用
mvn spring-boot:run
```

应用默认运行在 **http://localhost:8080**

## 📖 API 使用示例

### 1️⃣ 基础限流（每秒 5 次）

```bash
# 快速发送 10 次请求，观察限流效果
for i in {1..10}; do curl http://localhost:8080/api/basic; echo; done
```

**预期结果**：前 5 次成功，后 5 次返回限流提示

---

### 2️⃣ 令牌桶算法（允许突发）

```bash
# 每秒最多 10 次
curl http://localhost:8080/api/token-bucket
```

**特点**：短时间内可处理突发流量（如秒杀场景）

---

### 3️⃣ 滑动窗口（精确控制）

```bash
# 60 秒内最多 30 次
curl http://localhost:8080/api/sliding-window
```

**特点**：无边界突发问题，适合精准限流

---

### 4️⃣ 固定窗口（简单高效）

```bash
# 60 秒内最多 20 次
curl http://localhost:8080/api/fixed-window
```

**特点**：实现简单，但有边界突发问题

---

### 5️⃣ 登录接口限流（防暴力破解）

```bash
# 10 分钟内最多 5 次
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"wrong"}'
```

**预期结果**：5 次失败后，第 6 次返回 `"登录尝试过于频繁，请 10 分钟后再试"`

---

### 6️⃣ 基于 IP 的限流

```bash
curl http://localhost:8080/api/ip-based
```

**返回**：你的 IP 地址 + 限流状态

---

## 🧪 压力测试（使用 ab 或 wrk）

### 安装压测工具

```bash
# macOS
brew install httpd  # 包含 ab

# Ubuntu
sudo apt-get install apache2-utils

# Windows (使用 wrk)
# 下载：https://github.com/wg/wrk/releases
```

### 测试基础限流接口

```bash
# 10 个并发，共 100 个请求
ab -c 10 -n 100 http://localhost:8080/api/basic

# 观察结果：只有 5 个请求成功（1 秒内）
```

### 测试登录接口

```bash
# 20 个并发，共 100 个请求
ab -c 20 -n 100 -p login.json -T "application/json" \
   http://localhost:8080/api/login

# login.json 内容：
# {"username":"admin","password":"wrong"}
```

---

## 📊 测试效果对比

| 接口 | 限流规则 | 6 次/秒 测试结果 |
|------|----------|-------------------|
| `/api/basic` | 1秒5次 | ✅✅✅✅✅❌❌❌❌❌ |
| `/api/token-bucket` | 1秒10次 | ✅✅✅✅✅✅✅✅✅✅ |
| `/api/sliding-window` | 60秒30次 | ✅✅✅✅✅❌❌❌❌❌ |
| `/api/fixed-window` | 60秒20次 | ✅✅✅✅✅❌❌❌❌❌ |

---

## 🏗️ 项目结构

```
rate-limiter-demo/
├── src/
│   ├── main/
│   │   ├── java/com/demo/
│   │   │   ├── RateLimiterDemoApplication.java  # 启动类
│   │   │   ├── controller/
│   │   │   │   └── DemoController.java         # 6 个演示接口
│   │   │   └── exception/
│   │   │       └── GlobalExceptionHandler.java  # 全局异常处理
│   │   └── resources/
│   │       └── application.yml                  # 配置文件
│   └── test/
│       └── java/com/demo/
│           └── RateLimiterDemoApplicationTests.java  # 单元测试
└── pom.xml                                      # Maven 依赖
```

---

## 🔧 配置说明

### application.yml

```yaml
server:
  port: 8080

# 限流配置（对应 Starter 的配置项）
rate-limiter:
  enabled: true                  # 是否启用限流
  default-algorithm: TOKEN_BUCKET  # 默认算法
  redis:                         # 分布式限流配置（可选）
    host: localhost
    port: 6379
```

---

## 🎯 适用场景

| 场景 | 推荐算法 | 原因 |
|------|----------|------|
| **秒杀系统** | 令牌桶 | 允许突发流量，平滑限流 |
| **API 网关** | 滑动窗口 | 精确控制，防止单用户刷接口 |
| **登录/注册** | 固定窗口 | 简单有效，防止暴力破解 |
| **内部接口** | 固定窗口 | 实现简单，性能最好 |

---

## 🐛 常见问题

### Q1: 启动时报错 "Cannot find RateLimiter Starter"

**A**: 先执行 `mvn clean install -DskipTests` 安装 Starter 到本地仓库

### Q2: 限流不生效？

**A**: 检查：
1. `@RateLimit` 注解是否正确添加
2. `rate-limiter.enabled` 是否为 `true`
3. 方法是否为 `public`（Spring AOP 只拦截 public 方法）

### Q3: 如何返回 429 状态码？

**A**: 添加全局异常处理器（见下面的代码）

---

## 📚 进阶使用

### 自定义限流 Key（基于用户 ID）

```java
@GetMapping("/user/{id}")
@RateLimit(limit = 10, window = 60)
public String userApi(@PathVariable Long id) {
    // 实际使用中应解析 JWT Token 获取用户 ID
    return "Hello User " + id;
}
```

### 分布式限流（多实例共享）

```java
@RateLimit(
    limit = 1000,
    window = 60,
    distributed = true  // 启用分布式限流
)
@GetMapping("/distributed")
public String distributedLimiter() {
    return "Shared across all instances";
}
```

---

## 📄 License

Apache License 2.0

---

<div align="center">

**🚀 基于 [rate-limiter-spring-boot-starter](https://github.com/Keep888L/rate-limiter-spring-boot-starter) 构建**

⭐ 如果这个项目对你有帮助，欢迎 Star！

</div>