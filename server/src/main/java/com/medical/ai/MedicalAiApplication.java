package com.medical.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 医智通 - AI医疗知识问答智能体 启动类
 * <p>
 * 基于 Spring Boot 3.5.3 + Spring AI + 智谱GLM模型 构建
 * 提供7大医疗咨询模块：综合咨询、症状分析、疾病查询、药物咨询、健康管理、报告解读、心理健康
 * </p>
 */
@SpringBootApplication
public class MedicalAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicalAiApplication.class, args);
    }
}
