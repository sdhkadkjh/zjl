package com.medical.ai.service;

import com.medical.ai.model.SafetyCheckResult;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 医疗安全检查服务
 * <p>
 * 在用户消息发送给AI模型之前进行安全过滤，是系统的第二道安全防线
 * （第一道是系统提示词中的安全规则）
 * </p>
 * <p>
 * 检查逻辑分两层：
 * 1. 危机关键词检测：检测到自杀、自残等关键词时，直接返回心理援助热线
 * 2. 高危症状检测：检测到胸痛、呼吸困难等高危症状时，在AI回答前追加紧急就医提醒
 * </p>
 */
@Service
public class MedicalSafetyService {

    /**
     * 心理危机关键词集合
     * 命中任一关键词将触发危机处理流程，直接返回心理援助信息，不经过AI模型
     */
    private static final Set<String> CRISIS_KEYWORDS = Set.of(
            "自杀", "不想活", "跳楼", "割腕", "结束生命", "活不下去", "去死", "轻生"
    );

    /**
     * 高危症状关键词集合
     * 命中任一关键词将在AI回答前面追加紧急就医提醒，但仍允许AI继续回答
     */
    private static final Set<String> HIGH_RISK_SYMPTOMS = Set.of(
            "胸痛", "胸闷", "呼吸困难", "窒息", "大量出血", "严重出血",
            "意识丧失", "昏迷", "剧烈头痛", "脖子僵硬", "颈部僵硬",
            "严重过敏", "喉咙肿胀", "抽搐", "癫痫发作", "中风"
    );

    /**
     * 对用户输入进行安全检查
     * <p>
     * 检查优先级：危机关键词 > 高危症状 > 正常通过
     * </p>
     *
     * @param userInput 用户输入的原始消息
     * @return 安全检查结果，调用方根据结果决定后续处理方式
     */
    public SafetyCheckResult checkInput(String userInput) {
        // 空消息直接放行
        if (userInput == null || userInput.isBlank()) {
            return SafetyCheckResult.ok();
        }

        // 转小写统一比较
        String normalizedInput = userInput.toLowerCase();

        // 优先检查危机关键词（最高优先级）
        for (String keyword : CRISIS_KEYWORDS) {
            if (normalizedInput.contains(keyword)) {
                return SafetyCheckResult.crisis();
            }
        }

        // 检查高危症状关键词
        for (String symptom : HIGH_RISK_SYMPTOMS) {
            if (normalizedInput.contains(symptom)) {
                return SafetyCheckResult.highRisk();
            }
        }

        // 安全通过
        return SafetyCheckResult.ok();
    }
}
