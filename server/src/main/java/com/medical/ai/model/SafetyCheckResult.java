package com.medical.ai.model;

/**
 * 安全检查结果记录类
 * <p>
 * 用于封装用户输入的安全检测结果，包含三种状态：
 * - 正常通过（ok）：输入安全，正常走AI对话流程
 * - 危机检测（crisis）：检测到自杀/自残关键词，直接返回心理援助信息
 * - 高危症状（highRisk）：检测到胸痛/呼吸困难等高危症状，在AI回答前追加紧急提醒
 * </p>
 *
 * @param isAllowed        是否允许继续处理（危机情况为false）
 * @param crisisDetected   是否检测到心理危机关键词
 * @param highRiskDetected 是否检测到高危症状关键词
 * @param rejectionReason  拒绝原因（预留字段）
 */
public record SafetyCheckResult(
        boolean isAllowed,
        boolean crisisDetected,
        boolean highRiskDetected,
        String rejectionReason
) {
    /** 输入安全，允许正常处理 */
    public static SafetyCheckResult ok() {
        return new SafetyCheckResult(true, false, false, null);
    }

    /** 检测到心理危机，阻止AI回复，直接返回援助信息 */
    public static SafetyCheckResult crisis() {
        return new SafetyCheckResult(false, true, false, null);
    }

    /** 检测到高危症状，允许AI回复但在前面追加紧急就医提醒 */
    public static SafetyCheckResult highRisk() {
        return new SafetyCheckResult(true, false, true, null);
    }
}
