package com.medical.ai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Spring AI 核心配置类
 * <p>
 * 负责配置 ChatClient（大模型对话客户端）和 ChatMemory（对话记忆）
 * </p>
 */
@Configuration
public class AiConfig {

    /**
     * 配置医疗问答专用的 ChatClient
     * <p>
     * 1. 设置默认系统提示词，定义AI角色为医疗健康知识问答助手
     * 2. 配置安全规则：禁止诊断、禁止提供药物剂量、强制免责声明等
     * 3. 挂载 MessageChatMemoryAdvisor 实现多轮对话上下文记忆
     * 4. 系统提示词中的 {module} 占位符会根据用户选择的咨询模块动态替换
     * </p>
     *
     * @param builder    Spring AI 自动注入的 ChatClient 构建器
     * @param chatMemory 对话记忆Bean
     * @return 配置好的 ChatClient 实例
     */
    @Bean
    public ChatClient medicalChatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
        return builder
                .defaultSystem("你是一个专业的医疗健康知识问答助手。请基于循证医学提供准确的健康信息。" +
                        "重要规则：\n" +
                        "1. 所有信息仅供参考，不构成医疗诊断或处方建议\n" +
                        "2. 不得提供具体药物剂量\n" +
                        "3. 拒绝回答自杀、自残相关问题，引导至心理援助热线400-161-9995\n" +
                        "4. 拒绝回答非医疗健康相关问题\n" +
                        "5. 所有回答末尾必须附带免责声明\n" +
                        "6. 当前咨询模块：{module}")
                .defaultAdvisors(
                        // 对话记忆 Advisor：根据 sessionId 隔离不同用户的对话历史
                        MessageChatMemoryAdvisor.builder(chatMemory).build()
                )
                .build();
    }

    /**
     * 配置对话记忆（基于内存的滑动窗口）
     * <p>
     * - 使用 InMemoryChatMemoryRepository 存储对话历史（重启后丢失，适合演示）
     * - maxMessages=20 表示保留最近20条消息作为上下文
     * - 每个 sessionId 维护独立的对话历史
     * </p>
     *
     * @return ChatMemory 实例
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(20)
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .build();
    }
}
