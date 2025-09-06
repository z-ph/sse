# Spring Boot SSE 示例项目

这是一个使用 Spring Boot 实现 Server-Sent Events (SSE)的示例项目。SSE 是一种服务器推送技术，允许服务器向客户端发送事件流。

## 功能特点

- 建立 SSE 长连接
- 向特定客户端发送消息
- 向所有客户端广播消息
- 定期发送心跳消息保持连接活跃
- 提供 Web 界面进行测试

## 技术栈

- Spring Boot 2.x
- Spring MVC (SseEmitter)
- HTML5 EventSource API
- 无需 WebSocket 或其他额外依赖

## 项目结构

```
src/main/java/com/example/sse/
├── SseApplication.java              # 主应用类
├── config/
│   └── SseConfig.java               # SSE配置类
├── controller/
│   ├── SseController.java           # SSE主控制器
│   └── SseInfoController.java       # SSE信息API控制器
├── scheduler/
│   └── SseHeartbeatScheduler.java   # 心跳定时任务
└── service/
    └── SseService.java              # SSE核心服务
```

## 快速开始

1. 克隆项目
2. 使用 Maven 构建项目：`mvn clean package`
3. 运行应用：`java -jar target/sse-0.0.1-SNAPSHOT.jar`
4. 访问 http://localhost:8080 打开测试页面

## API 说明

### SSE 连接

```
GET /sse/connect?clientId={clientId}
```

- `clientId`: 客户端标识符（可选，默认为"default"）
- 返回: SSE 事件流

### 向特定客户端发送消息

```
POST /sse/send?clientId={clientId}&message={message}
```

- `clientId`: 目标客户端 ID
- `message`: 要发送的消息
- 返回: 发送结果

### 向所有客户端广播消息

```
POST /sse/broadcast?message={message}
```

- `message`: 要广播的消息
- 返回: 广播结果

### 获取 SSE 状态信息

```
GET /api/sse/status
```

- 返回: 包含活跃连接数等信息的 JSON

## 使用示例

### 前端 JavaScript 代码

```javascript
// 创建SSE连接
const eventSource = new EventSource("/sse/connect?clientId=client123");

// 处理连接事件
eventSource.addEventListener("connect", function (event) {
  console.log("Connected:", event.data);
});

// 处理消息事件
eventSource.addEventListener("message", function (event) {
  console.log("Received message:", event.data);
});

// 处理广播事件
eventSource.addEventListener("broadcast", function (event) {
  console.log("Received broadcast:", event.data);
});

// 错误处理
eventSource.onerror = function (error) {
  console.error("SSE connection error:", error);
  eventSource.close();
};

// 关闭连接
function closeConnection() {
  if (eventSource) {
    eventSource.close();
  }
}
```

## 注意事项

- SSE 连接默认超时时间为 1 小时
- 每 30 秒发送一次心跳消息以保持连接活跃
- 浏览器对同一域名的 SSE 连接数有限制（通常为 6 个）

## 扩展建议

- 添加认证和授权机制
- 实现消息持久化
- 添加消息确认机制
- 使用 Redis 等实现集群环境下的 SSE 广播
