<template>
  <div :class="['chat-message', message.isUser ? 'msg-user' : 'msg-ai']">
    <div :class="['avatar', message.isUser ? 'av-user' : 'av-ai']">
      <template v-if="message.isUser">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
          <circle cx="12" cy="7" r="4"/>
        </svg>
      </template>
      <template v-else>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
          <path d="M22 12h-4l-3 9L9 3l-3 9H2"/>
        </svg>
      </template>
    </div>
    <div class="bubble" v-html="renderedContent"></div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { marked } from 'marked'

const props = defineProps({
  message: { type: Object, required: true }
})

const renderedContent = computed(() => {
  if (props.message.isUser) return props.message.content
  return marked(props.message.content, { breaks: true, gfm: true })
})
</script>

<style scoped>
.chat-message {
  display: flex;
  gap: 12px;
  max-width: 82%;
  animation: fadeInUp 0.35s ease;
}

.msg-user {
  flex-direction: row-reverse;
  align-self: flex-end;
}

.msg-ai {
  align-self: flex-start;
}

/* ── Avatars ── */
.avatar {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: #fff;
  margin-top: 2px;
}

.av-user {
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  box-shadow: 0 2px 10px rgba(99, 102, 241, 0.25);
}

.av-ai {
  background: linear-gradient(135deg, var(--accent-dim), #00b89c);
  box-shadow: 0 2px 10px rgba(0, 212, 170, 0.2);
}

/* ── Bubbles ── */
.bubble {
  padding: 14px 18px;
  border-radius: var(--radius-lg);
  line-height: 1.75;
  font-size: 14px;
  word-break: break-word;
}

.msg-user .bubble {
  background: linear-gradient(135deg, rgba(99, 102, 241, 0.2), rgba(139, 92, 246, 0.15));
  color: var(--text-primary);
  border: 1px solid rgba(99, 102, 241, 0.15);
  border-bottom-right-radius: 4px;
}

.msg-ai .bubble {
  background: var(--bg-elevated);
  color: var(--text-primary);
  border: 1px solid var(--border);
  border-bottom-left-radius: 4px;
}

/* ── AI Markdown Rendering ── */
.msg-ai .bubble :deep(h1),
.msg-ai .bubble :deep(h2),
.msg-ai .bubble :deep(h3) {
  margin-top: 16px;
  margin-bottom: 6px;
  color: var(--accent);
  font-weight: 600;
}
.msg-ai .bubble :deep(h1) { font-size: 17px; }
.msg-ai .bubble :deep(h2) { font-size: 15px; }
.msg-ai .bubble :deep(h3) { font-size: 14px; }

.msg-ai .bubble :deep(p) {
  margin: 5px 0;
}

.msg-ai .bubble :deep(ul),
.msg-ai .bubble :deep(ol) {
  padding-left: 20px;
  margin: 6px 0;
}

.msg-ai .bubble :deep(li) {
  margin: 3px 0;
  color: var(--text-secondary);
}

.msg-ai .bubble :deep(li)::marker {
  color: var(--accent-dim);
}

.msg-ai .bubble :deep(strong) {
  color: var(--accent);
  font-weight: 600;
}

.msg-ai .bubble :deep(em) {
  color: var(--text-secondary);
}

.msg-ai .bubble :deep(hr) {
  border: none;
  border-top: 1px solid var(--border);
  margin: 14px 0;
}

.msg-ai .bubble :deep(blockquote) {
  border-left: 3px solid var(--accent-dim);
  padding: 6px 14px;
  background: var(--accent-soft);
  border-radius: 0 var(--radius-sm) var(--radius-sm) 0;
  color: var(--text-secondary);
  margin: 10px 0;
}

.msg-ai .bubble :deep(code) {
  background: rgba(0, 212, 170, 0.08);
  color: var(--accent);
  padding: 2px 7px;
  border-radius: 4px;
  font-size: 13px;
  font-family: 'SF Mono', 'Fira Code', monospace;
}

.msg-ai .bubble :deep(pre) {
  background: var(--bg-inset);
  color: var(--text-primary);
  padding: 16px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--border);
  overflow-x: auto;
  margin: 10px 0;
}

.msg-ai .bubble :deep(pre code) {
  background: none;
  color: inherit;
  padding: 0;
  font-size: 13px;
}

.msg-ai .bubble :deep(a) {
  color: var(--accent);
  text-decoration: none;
  border-bottom: 1px solid var(--accent-muted);
  transition: border-color 0.2s;
}

.msg-ai .bubble :deep(a:hover) {
  border-bottom-color: var(--accent);
}

.msg-ai .bubble :deep(table) {
  border-collapse: collapse;
  width: 100%;
  margin: 10px 0;
}

.msg-ai .bubble :deep(th),
.msg-ai .bubble :deep(td) {
  border: 1px solid var(--border);
  padding: 8px 12px;
  text-align: left;
  font-size: 13px;
}

.msg-ai .bubble :deep(th) {
  background: var(--bg-inset);
  color: var(--text-secondary);
  font-weight: 600;
}
</style>
