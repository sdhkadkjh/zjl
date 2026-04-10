<template>
  <div class="chat-window" ref="chatWindowRef">
    <!-- Welcome Screen -->
    <div v-if="chatStore.messages.length === 0 && !chatStore.isStreaming" class="welcome">

      <!-- Animated background orbs -->
      <div class="aurora">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
        <div class="orb orb-3"></div>
      </div>

      <div class="welcome-body">
        <!-- Heartbeat animation -->
        <div class="heartbeat-ring">
          <svg class="heartbeat-svg" viewBox="0 0 320 80" fill="none">
            <path
              class="heartbeat-path"
              d="M0 40 L60 40 L80 40 L100 15 L115 65 L130 25 L145 55 L160 40 L260 40 L320 40"
              stroke="var(--accent)"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-dasharray="600"
              stroke-dashoffset="600"
            />
          </svg>
          <div class="heartbeat-icon">
            <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="var(--accent)" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
              <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
            </svg>
          </div>
        </div>

        <h1 class="welcome-title">医智通</h1>
        <p class="welcome-sub">AI 驱动的医疗知识问答助手，为您提供智能健康咨询</p>

        <!-- Quick action grid -->
        <div class="quick-actions">
          <button
            v-for="(a, i) in quickActions"
            :key="a.module"
            class="qa-card"
            :style="{ '--i': i }"
            @click="handleQuickAction(a)"
          >
            <div class="qa-icon-wrap">{{ a.icon }}</div>
            <span class="qa-title">{{ a.title }}</span>
            <span class="qa-desc">{{ a.desc }}</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Messages -->
    <div v-else class="messages">
      <ChatMessage
        v-for="msg in chatStore.messages"
        :key="msg.id"
        :message="msg"
      />
      <div v-if="chatStore.isStreaming" class="chat-message ai streaming-msg">
        <div class="avatar ai-av">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
          </svg>
        </div>
        <div class="bubble" v-html="chatStore.streamingRendered || '<span class=typing-dots>思考中<span>.</span><span>.</span><span>.</span></span>'"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { useChatStore } from '../stores/chat'
import ChatMessage from './ChatMessage.vue'

const chatStore = useChatStore()
const chatWindowRef = ref(null)

const quickActions = [
  { module: 'symptom', icon: '🩺', title: '症状分析', desc: '描述症状，获取初步分析', prompt: '请描述您的症状，我会为您进行初步分析。' },
  { module: 'disease', icon: '📖', title: '疾病查询', desc: '查询常见疾病相关知识', prompt: '请告诉我您想了解哪种疾病？' },
  { module: 'drug',    icon: '💉', title: '药物咨询', desc: '了解药品用途与副作用', prompt: '请输入您想咨询的药品名称。' },
  { module: 'health',  icon: '🏃', title: '健康管理', desc: '获取慢病管理和健康建议', prompt: '请描述您的健康状况，我会提供个性化建议。' },
  { module: 'report',  icon: '📋', title: '报告解读', desc: '通俗化解读检验指标', prompt: '请输入您的检验报告指标，我会为您解读。' },
  { module: 'mental',  icon: '🧠', title: '心理健康', desc: '情绪评估与压力管理', prompt: '请描述您目前的心理状态或困扰。' }
]

function handleQuickAction(action) {
  chatStore.setModule(action.module)
  chatStore.sendMessage(action.prompt)
}

watch(
  () => [chatStore.messages.length, chatStore.streamingBuffer],
  () => {
    nextTick(() => {
      if (chatWindowRef.value) {
        chatWindowRef.value.scrollTop = chatWindowRef.value.scrollHeight
      }
    })
  },
  { deep: true }
)
</script>

<style scoped>
.chat-window {
  flex: 1;
  overflow-y: auto;
  position: relative;
}

/* ================================================================
   WELCOME
   ================================================================ */
.welcome {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  position: relative;
  overflow: hidden;
}

/* Animated aurora orbs */
.aurora {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.35;
}

.orb-1 {
  width: 340px;
  height: 340px;
  top: -10%;
  right: 5%;
  background: radial-gradient(circle, var(--accent) 0%, transparent 70%);
  animation: glow-pulse 8s ease-in-out infinite;
}

.orb-2 {
  width: 260px;
  height: 260px;
  bottom: 5%;
  left: 0%;
  background: radial-gradient(circle, var(--secondary) 0%, transparent 70%);
  animation: glow-pulse 10s ease-in-out infinite 2s;
}

.orb-3 {
  width: 200px;
  height: 200px;
  top: 40%;
  left: 30%;
  background: radial-gradient(circle, rgba(0, 212, 170, 0.4) 0%, transparent 70%);
  animation: glow-pulse 7s ease-in-out infinite 4s;
}

.welcome-body {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 40px 20px;
  animation: fadeInUp 0.8s ease;
}

/* Heartbeat animation */
.heartbeat-ring {
  position: relative;
  margin-bottom: 28px;
  width: 320px;
  height: 80px;
}

.heartbeat-path {
  animation: heartbeat-line 3s ease-in-out infinite alternate;
  filter: drop-shadow(0 0 6px var(--accent-glow));
}

.heartbeat-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 48px;
  height: 48px;
  border-radius: 50%;
  background: var(--bg-base);
  border: 1px solid var(--border-light);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 0 30px var(--accent-muted);
}

/* Title */
.welcome-title {
  font-family: var(--font-display);
  font-size: 40px;
  font-weight: 400;
  color: var(--text-primary);
  letter-spacing: 6px;
  margin-bottom: 10px;
}

.welcome-sub {
  font-size: 14px;
  color: var(--text-muted);
  max-width: 380px;
  line-height: 1.7;
  margin-bottom: 44px;
}

/* ── Quick Actions ── */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
  max-width: 560px;
  width: 100%;
}

.qa-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 22px 12px 18px;
  background: var(--bg-elevated);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  animation: fadeInUp 0.5s ease both;
  animation-delay: calc(var(--i) * 0.07s + 0.3s);
  opacity: 0;
  position: relative;
  overflow: hidden;
}

.qa-card::after {
  content: '';
  position: absolute;
  inset: 0;
  border-radius: inherit;
  opacity: 0;
  background: linear-gradient(135deg, var(--accent-soft), var(--secondary-muted));
  transition: opacity 0.3s;
}

.qa-card:hover {
  border-color: var(--accent-dim);
  transform: translateY(-3px);
  box-shadow: var(--shadow-glow), var(--shadow-md);
}

.qa-card:hover::after {
  opacity: 1;
}

.qa-icon-wrap {
  font-size: 28px;
  position: relative;
  z-index: 1;
}

.qa-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-primary);
  position: relative;
  z-index: 1;
}

.qa-desc {
  font-size: 11px;
  color: var(--text-muted);
  line-height: 1.4;
  position: relative;
  z-index: 1;
}

/* ================================================================
   MESSAGES
   ================================================================ */
.messages {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 820px;
  margin: 0 auto;
  width: 100%;
  padding: 28px 24px;
}

/* Streaming */
.streaming-msg {
  animation: fadeIn 0.3s ease;
}

.streaming-msg .bubble {
  background: var(--bg-elevated);
  border: 1px dashed var(--border-light);
  border-radius: var(--radius-lg);
  border-top-left-radius: 4px;
}

/* Typing dots */
:deep(.typing-dots) {
  color: var(--text-muted);
}
:deep(.typing-dots span) {
  animation: pulse 1.2s ease-in-out infinite;
}
:deep(.typing-dots span:nth-child(2)) {
  animation-delay: 0.2s;
}
:deep(.typing-dots span:nth-child(3)) {
  animation-delay: 0.4s;
}
</style>
