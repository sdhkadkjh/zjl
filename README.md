# 医智通 — AI 医疗知识问答助手

基于 **Spring AI + Vue 3** 构建的智能医疗知识问答系统，通过 SSE 流式传输实现实时 AI 对话，提供症状分析、疾病查询、药物咨询、健康管理、报告解读、心理健康等 7 大医疗咨询模块。

## 项目架构

```
medical-ai-agent/
├── server/                          # 后端 — Spring Boot 3.5.3 + Spring AI
│   └── src/main/java/com/medical/ai/
│       ├── MedicalAiApplication.java    # 启动类
│       ├── config/
│       │   ├── AiConfig.java            # AI 客户端 & 对话记忆配置
│       │   └── CorsConfig.java          # 跨域配置
│       ├── controller/
│       │   └── ChatController.java      # SSE 流式聊天接口
│       ├── model/
│       │   ├── ChatRequest.java         # 请求 DTO
│       │   └── SafetyCheckResult.java   # 安全检查结果
│       └── service/
│           ├── MedicalChatService.java   # 核心聊天业务逻辑
│           └── MedicalSafetyService.java # 医疗安全审查服务
│
└── web/                             # 前端 — Vue 3 + Vite 6
    └── src/
        ├── main.js                      # 应用入口
        ├── App.vue                      # 根组件
        ├── api/chat.js                  # SSE 流式请求封装
        ├── stores/chat.js               # Pinia 状态管理
        ├── assets/styles/main.css       # 全局设计系统
        └── components/
            ├── Sidebar.vue              # 侧边栏导航
            ├── ChatWindow.vue           # 聊天窗口 & 欢迎页
            ├── ChatMessage.vue          # 消息气泡（Markdown 渲染）
            ├── ChatInput.vue            # 输入框 & 发送控制
            └── DisclaimerBanner.vue     # 医疗免责声明
```

## 技术栈

| 层级 | 技术 | 说明 |
|------|------|------|
| **后端框架** | Spring Boot 3.5.3 | Java 21 |
| **AI 集成** | Spring AI 1.0.0 | ZhipuAI GLM-4-Flash |
| **流式通信** | WebFlux Flux + SseEmitter | 双模式 SSE |
| **前端框架** | Vue 3.5 | Composition API |
| **状态管理** | Pinia 2.3 | 响应式 Store |
| **构建工具** | Vite 6 | 前端开发 & 打包 |
| **Markdown** | Marked 15 | AI 回复实时渲染 |

## 功能特性

### 7 大咨询模块

| 模块 | ID | 说明 |
|------|----|------|
| 综合咨询 | `general` | 通用健康问题解答 |
| 症状分析 | `symptom` | 根据症状进行初步分析 |
| 疾病查询 | `disease` | 查询常见疾病知识 |
| 药物咨询 | `drug` | 药品用途、副作用等信息 |
| 健康管理 | `health` | 慢病管理与健康建议 |
| 报告解读 | `report` | 通俗化解读检验指标 |
| 心理健康 | `mental` | 情绪评估与压力管理 |

### 安全机制

- **危机关键词检测** — 识别自杀、自伤等表述，直接返回心理援助信息（不经过 AI）
- **高风险症状标记** — 胸痛、呼吸困难等紧急症状，添加就医提醒
- **AI 提示词约束** — 系统提示词禁止诊断、禁止给药剂量建议
- **全局免责声明** — 所有 AI 回复自动附加"仅供参考"声明

### 前端交互

- SSE 流式逐字输出，实时 Markdown 渲染
- 对话记忆（滑动窗口 20 条），保持上下文连贯
- 欢迎页快速入口，一键发起模块咨询
- 支持中断生成，随时停止 AI 回复

## 快速开始

### 环境要求

- **Java 21+**
- **Node.js 18+**
- **Maven 3.8+**
- **智谱 AI API Key**（[申请地址](https://open.bigmodel.cn/)）

### 1. 配置 API Key

编辑 `server/src/main/resources/application-local.yml`：

```yaml
spring:
  ai:
    zhipuai:
      api-key: 你的智谱AI_API_KEY
```

### 2. 启动后端

```bash
cd server
mvn spring-boot:run
```

后端启动在 `http://localhost:8081/api`

### 3. 启动前端

```bash
cd web
npm install
npm run dev
```

前端启动在 `http://localhost:5173`，Vite 自动代理 `/api` 到后端。

## API 接口

### SSE 流式聊天（推荐）

```
GET /api/chat/stream?sessionId={}&message={}&module={}
```

- **sessionId** — 会话 ID，用于维护对话上下文
- **message** — 用户输入（最大 2000 字）
- **module** — 咨询模块（默认 `general`）

返回 `text/event-stream`，逐块推送 AI 回复，以 `[DONE]` 结束。

### SSE 流式聊天（兼容模式）

```
GET /api/chat/sse?sessionId={}&message={}&module={}
```

基于 `SseEmitter` 实现，兼容性更好，5 分钟超时。

## 项目配置

### 后端（application.yml）

```yaml
server:
  port: 8081
  servlet:
    context-path: /api

spring:
  ai:
    zhipuai:
      base-url: https://open.bigmodel.cn/api/paas/
      chat:
        options:
          model: glm-4-flash       # 模型
          temperature: 0.7          # 创造性
          max-tokens: 2048          # 最大输出长度
```

### 前端（vite.config.js）

```javascript
server: {
  port: 5173,
  proxy: {
    '/api': {
      target: 'http://localhost:8081',  // 后端地址
      changeOrigin: true
    }
  }
}
```

## 打包部署

### 后端

```bash
cd server
mvn clean package -DskipTests
java -jar target/medical-ai-agent-1.0.0.jar
```

### 前端

```bash
cd web
npm run build
```

产物输出到 `web/dist/`，可部署到 Nginx 等静态服务器，需配置反向代理 `/api` 到后端。

## 免责声明

> 本系统提供的健康信息仅供参考，不能替代专业医疗建议、诊断或治疗。如有健康问题，请及时咨询专业医疗人员。
