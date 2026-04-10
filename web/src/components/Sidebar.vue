<template>
  <aside class="sidebar">
    <!-- Ambient glow -->
    <div class="sidebar-glow"></div>

    <div class="sidebar-inner">
      <!-- Logo -->
      <div class="logo-section">
        <div class="logo-mark">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
          </svg>
        </div>
        <div class="logo-text">
          <span class="logo-name">医智通</span>
          <span class="logo-tagline">Medical AI Assistant</span>
        </div>
      </div>

      <!-- New Session -->
      <button class="new-btn" @click="chatStore.newSession()">
        <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"><line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/></svg>
        <span>新建对话</span>
      </button>

      <!-- Modules -->
      <div class="modules-section">
        <span class="section-label">咨询模块</span>
        <nav class="module-nav">
          <button
            v-for="(mod, i) in modules"
            :key="mod.id"
            :class="['mod-item', { active: chatStore.currentModule === mod.id }]"
            @click="chatStore.setModule(mod.id)"
            :style="{ '--i': i }"
          >
            <span class="mod-icon">{{ mod.icon }}</span>
            <span class="mod-label">{{ mod.name }}</span>
            <span v-if="chatStore.currentModule === mod.id" class="mod-indicator"></span>
          </button>
        </nav>
      </div>

      <!-- Footer -->
      <div class="sidebar-foot">
        <div class="foot-divider"></div>
        <div class="foot-meta">
          <span>Spring AI · Java 21</span>
        </div>
      </div>
    </div>
  </aside>
</template>

<script setup>
import { useChatStore } from '../stores/chat'
const chatStore = useChatStore()

const modules = [
  { id: 'general', name: '综合咨询', icon: '💊' },
  { id: 'symptom', name: '症状分析', icon: '🩺' },
  { id: 'disease', name: '疾病查询', icon: '📖' },
  { id: 'drug',    name: '药物咨询', icon: '💉' },
  { id: 'health',  name: '健康管理', icon: '🏃' },
  { id: 'report',  name: '报告解读', icon: '📋' },
  { id: 'mental',  name: '心理健康', icon: '🧠' }
]
</script>

<style scoped>
.sidebar {
  width: var(--sidebar-w);
  flex-shrink: 0;
  position: relative;
  background: var(--bg-surface);
  border-right: 1px solid var(--border);
  overflow: hidden;
}

/* Ambient top glow */
.sidebar-glow {
  position: absolute;
  top: -60px;
  left: 50%;
  transform: translateX(-50%);
  width: 200px;
  height: 160px;
  background: radial-gradient(ellipse, var(--accent-muted) 0%, transparent 70%);
  pointer-events: none;
  animation: glow-pulse 6s ease-in-out infinite;
}

.sidebar-inner {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 28px 18px 20px;
}

/* ── Logo ── */
.logo-section {
  display: flex;
  align-items: center;
  gap: 14px;
  margin-bottom: 28px;
}

.logo-mark {
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: linear-gradient(135deg, var(--accent-dim), var(--secondary));
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  box-shadow: 0 4px 20px rgba(0, 212, 170, 0.2);
}

.logo-name {
  display: block;
  font-family: var(--font-display);
  font-size: 22px;
  font-weight: 400;
  color: var(--text-primary);
  letter-spacing: 1px;
}

.logo-tagline {
  display: block;
  font-size: 10.5px;
  letter-spacing: 1.5px;
  text-transform: uppercase;
  color: var(--text-muted);
  margin-top: 2px;
}

/* ── New Session ── */
.new-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  width: 100%;
  padding: 11px;
  background: transparent;
  border: 1px dashed var(--border-light);
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  font-family: var(--font-body);
  font-size: 13.5px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s ease;
  margin-bottom: 28px;
}

.new-btn:hover {
  background: var(--accent-soft);
  border-color: var(--accent-dim);
  color: var(--accent);
}

/* ── Modules ── */
.modules-section {
  flex: 1;
  min-height: 0;
}

.section-label {
  display: block;
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: var(--text-faint);
  padding-left: 12px;
  margin-bottom: 8px;
}

.module-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.mod-item {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 10px 12px;
  background: transparent;
  border: none;
  border-radius: var(--radius-sm);
  color: var(--text-muted);
  font-family: var(--font-body);
  font-size: 13.5px;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: left;
}

.mod-item:hover {
  color: var(--text-secondary);
  background: rgba(255, 255, 255, 0.03);
}

.mod-item.active {
  color: var(--text-primary);
  background: var(--accent-soft);
}

.mod-item.active::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  border-radius: 0 4px 4px 0;
  background: var(--accent);
  box-shadow: 0 0 10px var(--accent-glow);
}

.mod-icon {
  font-size: 16px;
  width: 26px;
  text-align: center;
  flex-shrink: 0;
}

.mod-label {
  flex: 1;
}

.mod-indicator {
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--accent);
  box-shadow: 0 0 8px var(--accent-glow);
  flex-shrink: 0;
}

/* ── Footer ── */
.sidebar-foot {
  margin-top: auto;
  padding-top: 16px;
}

.foot-divider {
  height: 1px;
  background: linear-gradient(90deg, transparent, var(--border), transparent);
  margin-bottom: 14px;
}

.foot-meta {
  text-align: center;
  font-size: 10.5px;
  color: var(--text-faint);
  letter-spacing: 0.5px;
}
</style>
