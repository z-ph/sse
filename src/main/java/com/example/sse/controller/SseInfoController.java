package com.example.sse.controller;

import com.example.sse.service.SseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/sse")
public class SseInfoController {

    private final SseService sseService;

    @Autowired
    public SseInfoController(SseService sseService) {
        this.sseService = sseService;
    }

    /**
     * 获取SSE连接状态信息
     * @return 包含连接数等信息的Map
     */
    @GetMapping("/status")
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("activeConnections", sseService.getActiveClientCount());
        status.put("timestamp", System.currentTimeMillis());
        return status;
    }
}
