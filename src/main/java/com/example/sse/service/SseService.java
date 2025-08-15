package com.example.sse.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SseService {
    private static final Logger logger = LoggerFactory.getLogger(SseService.class);

    // 默认超时时间设置为1小时
    private static final long SSE_SESSION_TIMEOUT = 60 * 60 * 1000L;

    // 使用ConcurrentHashMap来存储客户端连接，保证线程安全
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * 创建新的SSE连接
     * @param clientId 客户端ID
     * @return SseEmitter 实例
     */
    public SseEmitter createEmitter(String clientId) {
        // 移除可能存在的旧连接
        removeEmitter(clientId);

        SseEmitter emitter = new SseEmitter(SSE_SESSION_TIMEOUT);

        // 设置超时回调
        emitter.onTimeout(() -> {
            logger.info("SSE connection timeout for client: {}", clientId);
            removeEmitter(clientId);
        });

        // 设置完成回调
        emitter.onCompletion(() -> {
            logger.info("SSE connection completed for client: {}", clientId);
            removeEmitter(clientId);
        });

        // 设置错误回调
        emitter.onError(ex -> {
            logger.error("SSE connection error for client: {}", clientId, ex);
            removeEmitter(clientId);
        });

        // 存储新创建的emitter
        emitters.put(clientId, emitter);
        logger.info("SSE connection established for client: {}", clientId);

        // 发送连接成功事件
        try {
            emitter.send(SseEmitter.event()
                    .name("connect")
                    .data("Connected successfully!"));
        } catch (IOException e) {
            logger.error("Error sending initial connection message to client: {}", clientId, e);
            removeEmitter(clientId);
            return new SseEmitter();  // 返回一个新的emitter，避免客户端收到错误
        }

        return emitter;
    }

    /**
     * 向特定客户端发送消息
     * @param clientId 客户端ID
     * @param message 消息内容
     * @return 发送结果
     */
    public String sendToClient(String clientId, String message) {
        SseEmitter emitter = emitters.get(clientId);
        if (emitter == null) {
            return "Client not connected: " + clientId;
        }

        try {
            emitter.send(SseEmitter.event()
                    .name("message")
                    .data(message));
            logger.info("Message sent to client {}: {}", clientId, message);
            return "Message sent to client: " + clientId;
        } catch (IOException e) {
            logger.error("Error sending message to client: {}", clientId, e);
            removeEmitter(clientId);
            return "Error sending message to client: " + clientId;
        }
    }

    /**
     * 向所有连接的客户端广播消息
     * @param message 广播消息
     * @return 广播结果
     */
    public String broadcastToAll(String message) {
        if (emitters.isEmpty()) {
            return "No clients connected";
        }

        // 记录当前连接数
        int clientCount = emitters.size();
        int successCount = 0;

        // 向所有客户端发送消息
        for (Map.Entry<String, SseEmitter> entry : emitters.entrySet()) {
            try {
                entry.getValue().send(SseEmitter.event()
                        .name("broadcast")
                        .data(message));
                successCount++;
            } catch (IOException e) {
                logger.error("Error broadcasting to client: {}", entry.getKey(), e);
                removeEmitter(entry.getKey());
            }
        }

        logger.info("Broadcast message to {}/{} clients: {}", successCount, clientCount, message);
        return String.format("Broadcast message to %d/%d clients", successCount, clientCount);
    }

    /**
     * 移除指定客户端的连接
     * @param clientId 客户端ID
     */
    private void removeEmitter(String clientId) {
        SseEmitter emitter = emitters.remove(clientId);
        if (emitter != null) {
            emitter.complete();
            logger.info("Removed SSE connection for client: {}", clientId);
        }
    }

    /**
     * 获取当前连接的客户端数量
     * @return 客户端数量
     */
    public int getActiveClientCount() {
        return emitters.size();
    }
}
