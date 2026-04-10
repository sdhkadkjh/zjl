<template>
  <div class="input-area">
    <div class="input-shell">
      <div class="input-inner">
        <textarea
          ref="textareaRef"
          v-model="text"
          @keydown.enter.exact.prevent="send"
          placeholder="描述您的健康问题..."
          :disabled="chatStore.isStreaming"
          rows="1"
        />
        <button
          v-if="chatStore.isStreaming"
          class="action-btn stop-btn"
          @click="chatStore.stopStreaming()"
        >
          <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor">
            <rect x="6" y="6" width="12" height="12" rx="2"/>
          </svg>
          <span>停止</span>
        </button>
        <button
          v-else
          class="action-btn send-btn"
          @click="send"
          :disabled="!text.trim()"
        >
          <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
            <line x1="22" y1="2" x2="11" y2="13"/>
            <polygon points="22 2 15 22 11 13 2 9 22 2"/>
          </svg>
        </button>
      </div>
      <p class="hint">Enter 发送 · Shift+Enter 换行 · 仅供参考，不构成医疗建议</p>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import { useChatStore } from '../stores/chat'

const chatStore = useChatStore()
const text = ref('')
const textareaRef = ref(null)

watch(text, () => {
  nextTick(() => {
    const el = textareaRef.value
    if (el) {
      el.style.height = 'auto'
      el.style.height = Math.min(el.scrollHeight, 120) + 'px'
    }
  })
})

function send() {
  if (!text.value.trim() || chatStore.isStreaming) return
  chatStore.sendMessage(text.value.trim())
  text.value = ''
  nextTick(() => {
    if (textareaRef.value) {
      textareaRef.value.style.height = 'auto'
    }
  })
}
</script>

<style scoped>
.input-area {
  flex-shrink: 0;
  padding: 12px 24px 18px;
  background: linear-gradient(180deg, transparent 0%, var(--bg-base) 40%);
  position: relative;
}

.input-shell {
  max-width: 820px;
  margin: 0 auto;
}

.input-inner {
  display: flex;
  align-items: flex-end;
  gap: 10px;
  background: var(--bg-elevated);
  border: 1px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 10px 10px 10px 18px;
  transition: all 0.3s ease;
}

.input-inner:focus-within {
  border-color: var(--accent-dim);
  box-shadow: 0 0 0 3px var(--accent-soft), var(--shadow-glow);
}

textarea {
  flex: 1;
  border: none;
  background: transparent;
  resize: none;
  font-family: var(--font-body);
  font-size: 14px;
  line-height: 1.5;
  outline: none;
  color: var(--text-primary);
  max-height: 120px;
  padding: 4px 0;
}

textarea::placeholder {
  color: var(--text-faint);
}

textarea:disabled {
  opacity: 0.4;
}

/* ── Buttons ── */
.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 9px 16px;
  border-radius: var(--radius-sm);
  border: none;
  cursor: pointer;
  font-family: var(--font-body);
  font-size: 13px;
  font-weight: 600;
  transition: all 0.25s ease;
  white-space: nowrap;
  flex-shrink: 0;
}

.send-btn {
  width: 40px;
  height: 40px;
  padding: 0;
  background: var(--accent);
  color: var(--bg-base);
  border-radius: 10px;
}

.send-btn:hover:not(:disabled) {
  background: #00e8bb;
  box-shadow: 0 0 20px var(--accent-glow);
  transform: translateY(-1px);
}

.send-btn:disabled {
  opacity: 0.15;
  cursor: not-allowed;
}

.stop-btn {
  background: rgba(248, 113, 113, 0.15);
  color: var(--danger);
  border: 1px solid rgba(248, 113, 113, 0.2);
}

.stop-btn:hover {
  background: rgba(248, 113, 113, 0.25);
}

.hint {
  text-align: center;
  font-size: 10.5px;
  color: var(--text-faint);
  margin-top: 10px;
  letter-spacing: 0.3px;
}
</style>
