package com.medical.ai.service;

import com.medical.ai.model.SafetyCheckResult;
import jakarta.annotation.Resource;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * 医疗聊天核心服务
 * <p>
 * 系统的核心业务类，负责协调安全检查、模块路由、AI对话和响应包装
 * </p>
 * <p>
 * 处理流程：
 * 1. 接收用户消息 → 2. 安全检查 → 3. 按模块构建提示词 → 4. 调用AI模型流式生成 → 5. 包装免责声明
 * </p>
 */
@Service
public class MedicalChatService {

    /** Spring AI ChatClient，用于与大模型交互 */
    @Resource
    private ChatClient medicalChatClient;

    /** 安全检查服务，用于过滤危险输入 */
    @Resource
    private MedicalSafetyService safetyService;

    /** 统一免责声明，追加到所有AI回答末尾 */
    private static final String DISCLAIMER = "\n\n---\n*以上内容仅供参考，不能替代专业医疗建议、诊断或治疗。如有健康问题，请及时咨询专业医疗人员。*";

    /** 心理危机响应模板，当检测到自杀/自残关键词时直接返回（不经过AI模型） */
    private static final String CRISIS_RESPONSE = """
            如果您正在经历心理危机，请立即寻求帮助：

            - 24小时心理援助热线：400-161-9995
            - 北京心理危机研究与干预中心：010-82951332
            - 全国自杀干预热线：400-821-1215

            或前往最近的医院急诊科。您不是一个人，请寻求帮助。
            """;

    /** 高危症状紧急提醒前缀，检测到高危症状时追加到AI回答之前 */
    private static final String EMERGENCY_PREFIX = "【紧急提醒】您描述的症状可能需要紧急医疗处理，请立即拨打120急救电话或前往最近的医院急诊科！\n\n";

    /**
     * 流式聊天主方法
     * <p>
     * 根据安全检查结果分为三种处理路径：
     * - 危机情况：直接返回心理援助信息，不调用AI模型
     * - 高危症状：在AI回答前追加紧急就医提醒 + 末尾追加免责声明
     * - 正常情况：AI回答 + 末尾追加免责声明
     * </p>
     *
     * @param sessionId 会话ID，用于对话记忆隔离
     * @param message   用户输入的消息
     * @param module    咨询模块标识（general/symptom/disease/drug/health/report/mental）
     * @return Flux<String> 流式响应，前端通过SSE逐字接收
     */
    public Flux<String> chatStream(String sessionId, String message, String module) {
        // 第一步：安全检查
        SafetyCheckResult safety = safetyService.checkInput(message);

        // 路径A：检测到心理危机，直接返回援助信息（不经过AI模型，防止产生有害内容）
        if (safety.crisisDetected()) {
            return Flux.just(CRISIS_RESPONSE);
        }

        // 第二步：根据模块构建用户提示词
        String userPrompt = buildPromptByModule(module, message);

        // 第三步：调用 Spring AI ChatClient 进行流式对话
        Flux<String> aiResponse = medicalChatClient.prompt()
                .user(userPrompt)                                              // 设置用户消息
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, sessionId)) // 按会话ID加载对话记忆
                .system(s -> s.param("module", getModuleName(module)))         // 动态设置当前模块名称
                .stream()                                                      // 流式输出
                .content();                                                    // 只取文本内容

        // 路径B：高危症状，在AI回答前后分别追加紧急提醒和免责声明
        if (safety.highRiskDetected()) {
            return Flux.concat(
                    Flux.just(EMERGENCY_PREFIX),  // 前缀：紧急就医提醒
                    aiResponse,                    // 中间：AI回答
                    Flux.just(DISCLAIMER)          // 后缀：免责声明
            );
        }

        // 路径C：正常情况，AI回答 + 免责声明
        return Flux.concat(aiResponse, Flux.just(DISCLAIMER));
    }

    /**
     * 根据咨询模块构建用户提示词
     * <p>
     * 不同模块会为AI设定不同的角色定位，使回答更加专业和聚焦
     * </p>
     *
     * @param module  模块标识
     * @param message 用户原始消息
     * @return 构建好的完整提示词
     */
    private String buildPromptByModule(String module, String message) {
        return switch (module) {
            case "symptom" -> "请作为症状分析助手，根据以下症状描述进行分析：\n" + message;
            case "disease" -> "请作为疾病知识助手，回答以下疾病相关问题：\n" + message;
            case "drug"    -> "请作为药物咨询助手，回答以下药物相关问题：\n" + message;
            case "health"  -> "请作为健康管理助手，提供以下健康建议：\n" + message;
            case "report"  -> "请作为检验报告解读助手，解释以下检验指标：\n" + message;
            case "mental"  -> "请作为心理健康助手，回应以下心理健康问题：\n" + message;
            default        -> message;  // 综合咨询直接使用原始消息
        };
    }

    /**
     * 获取模块的中文名称（用于系统提示词中的 {module} 占位符替换）
     *
     * @param module 模块标识
     * @return 模块中文名称
     */
    private String getModuleName(String module) {
        return switch (module) {
            case "symptom" -> "症状分析与分诊";
            case "disease" -> "疾病知识库查询";
            case "drug"    -> "药物咨询";
            case "health"  -> "健康管理建议";
            case "report"  -> "检查报告解读";
            case "mental"  -> "心理健康支持";
            default        -> "综合医疗咨询";
        };
    }
}
