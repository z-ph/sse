package com.example.sse.controller;

import com.example.sse.service.SseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/sse")
public class SseController {

    private final SseService sseService;

    @Autowired
    public SseController(SseService sseService) {
        this.sseService = sseService;
    }

    /**
     * 建立SSE连接
     * @param clientId 客户端ID，用于标识不同的客户端
     * @return SseEmitter 用于发送服务器事件的发射器
     */
    @GetMapping(value = "/connect", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter connect(@RequestParam(defaultValue = "default") String clientId) {
        return sseService.createEmitter(clientId);
    }

    /**
     * 向指定客户端发送消息
     * @param clientId 客户端ID
     * @param message 要发送的消息
     * @return 发送结果
     */
    @PostMapping("/send")
    public String sendToClient(@RequestParam String clientId, @RequestParam String message) {
        return sseService.sendToClient(clientId, message);
    }

    /**
     * 向所有客户端广播消息
     * @param message 要广播的消息
     * @return 广播结果
     */
    @PostMapping("/broadcast")
    public String broadcast(@RequestParam String message) {
        return sseService.broadcastToAll(message);
    }
}
