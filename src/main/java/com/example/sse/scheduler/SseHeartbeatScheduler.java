package com.example.sse.scheduler;

import com.example.sse.service.SseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class SseHeartbeatScheduler {
    private static final Logger logger = LoggerFactory.getLogger(SseHeartbeatScheduler.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final SseService sseService;

    @Autowired
    public SseHeartbeatScheduler(SseService sseService) {
        this.sseService = sseService;
    }

    /**
     * 每30秒发送一次心跳消息
     * 这有助于保持连接活跃，并防止某些代理服务器因为长时间没有数据传输而关闭连接
     */
    @Scheduled(fixedRate = 30000)
    public void sendHeartbeat() {
        int activeClients = sseService.getActiveClientCount();
        if (activeClients > 0) {
            String timestamp = LocalDateTime.now().format(formatter);
            String heartbeatMessage = String.format("Heartbeat: %s", timestamp);
            logger.debug("Sending heartbeat to {} active clients", activeClients);
            sseService.broadcastToAll(heartbeatMessage);
        }
    }
}
