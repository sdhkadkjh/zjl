package com.medical.ai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 聊天请求参数
 * <p>
 * 封装前端发送的聊天请求，包含用户消息、会话ID和咨询模块
 * </p>
 */
@Data
public class ChatRequest {

    /** 用户输入的消息内容 */
    @NotBlank(message = "消息不能为空")
    @Size(max = 2000, message = "消息长度不能超过2000字")
    private String message;

    /** 会话ID，用于隔离不同用户的对话上下文记忆 */
    private String sessionId;

    /**
     * 咨询模块标识
     * 可选值：general(综合)、symptom(症状分析)、disease(疾病查询)、
     *         drug(药物咨询)、health(健康管理)、report(报告解读)、mental(心理健康)
     */
    private String module = "general";
}
