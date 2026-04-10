package com.medical.ai.controller;

import com.medical.ai.service.MedicalChatService;
import jakarta.annotation.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 聊天控制器
 * <p>
 * 提供两个SSE流式聊天接口，前端通过 EventSource 连接接收AI逐字输出：
 * - /chat/stream：基于 Reactor Flux 的流式接口（推荐）
 * - /chat/sse：基于 SseEmitter 的流式接口（兼容性更好）
 * </p>
 * <p>
 * 接口参数：
 * - sessionId：会话ID，用于区分不同用户的对话上下文
 * - message：用户输入的消息
 * - module：咨询模块（general/symptom/disease/drug/health/report/mental）
 * </p>
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

    @Resource
    private MedicalChatService medicalChatService;

    /** 线程池，用于异步执行SSE流式推送 */
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * 流式聊天接口（Reactor Flux 方式）
     * <p>
     * 直接返回 Flux<String>，Spring WebFlux 自动将其转为 SSE 事件流
     * 适合配合 WebFlux 环境使用，响应式性能更好
     * </p>
     *
     * @param sessionId 会话ID
     * @param message   用户消息
     * @param module    咨询模块
     * @return SSE 文本事件流
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(
            @RequestParam String sessionId,
            @RequestParam String message,
            @RequestParam(defaultValue = "general") String module) {

        return medicalChatService.chatStream(sessionId, message, module);
    }

    /**
     * 流式聊天接口（SseEmitter 方式）
     * <p>
     * 使用 Spring MVC 的 SseEmitter 推送事件，兼容性更好
     * 前端通过 EventSource 连接，接收 message 类型和 done 类型的 SSE 事件
     * </p>
     * <p>
     * 事件流格式：
     * - data: AI回答的文本片段（逐字推送）
     * - event: done, data: [DONE]（回答完成的信号）
     * </p>
     *
     * @param sessionId 会话ID（可选，为空时自动生成）
     * @param message   用户消息
     * @param module    咨询模块
     * @return SseEmitter 实例
     */
    @GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatSse(
            @RequestParam(required = false) String sessionId,
            @RequestParam String message,
            @RequestParam(defaultValue = "general") String module) {

        // 如果未提供 sessionId，自动生成一个
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString();
        }

        // 使用 final 变量以便在 lambda 中引用
        final String sid = sessionId;

        // 创建 SseEmitter，超时时间5分钟
        SseEmitter emitter = new SseEmitter(300_000L);

        // 在独立线程中异步推送AI流式响应
        executor.execute(() -> {
            try {
                medicalChatService.chatStream(sid, message, module)
                        .subscribe(
                                // 正常数据：逐片段推送给前端
                                chunk -> {
                                    try {
                                        emitter.send(SseEmitter.event().data(chunk));
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                },
                                // 错误处理
                                emitter::completeWithError,
                                // 完成信号：发送 done 事件通知前端回答结束
                                () -> {
                                    try {
                                        emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                                        emitter.complete();
                                    } catch (IOException e) {
                                        emitter.completeWithError(e);
                                    }
                                }
                        );
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }
}
