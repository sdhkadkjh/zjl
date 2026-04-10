import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { chatWithSSE } from '../api/chat'
import { marked } from 'marked'

export const useChatStore = defineStore('chat', () => {
  const messages = ref([])
  const sessionId = ref(generateId())
  const currentModule = ref('general')
  const isStreaming = ref(false)
  const streamingBuffer = ref('')
  const currentController = ref(null)

  const streamingRendered = computed(() => {
    if (!streamingBuffer.value) return ''
    return marked(streamingBuffer.value, { breaks: true, gfm: true })
  })

  function generateId() {
    return 'session-' + Date.now() + '-' + Math.random().toString(36).substring(2, 9)
  }

  function sendMessage(text) {
    if (!text.trim() || isStreaming.value) return

    messages.value.push({
      id: Date.now(),
      content: text,
      isUser: true,
      timestamp: new Date()
    })

    isStreaming.value = true
    streamingBuffer.value = ''

    currentController.value = chatWithSSE(
      sessionId.value,
      text,
      currentModule.value,
      {
        onMessage: (chunk) => {
          streamingBuffer.value += chunk
        },
        onDone: () => {
          if (streamingBuffer.value.trim()) {
            messages.value.push({
              id: Date.now(),
              content: streamingBuffer.value.trim(),
              isUser: false,
              timestamp: new Date()
            })
          }
          streamingBuffer.value = ''
          isStreaming.value = false
          currentController.value = null
        },
        onError: (err) => {
          console.error('SSE error:', err)
          streamingBuffer.value = ''
          isStreaming.value = false
          currentController.value = null
        }
      }
    )
  }

  function stopStreaming() {
    if (currentController.value) {
      currentController.value.abort()
      currentController.value = null
    }
    if (streamingBuffer.value.trim()) {
      messages.value.push({
        id: Date.now(),
        content: streamingBuffer.value.trim(),
        isUser: false,
        timestamp: new Date()
      })
    }
    streamingBuffer.value = ''
    isStreaming.value = false
  }

  function setModule(module) {
    currentModule.value = module
  }

  function newSession() {
    stopStreaming()
    sessionId.value = generateId()
    messages.value = []
  }

  return {
    messages,
    sessionId,
    currentModule,
    isStreaming,
    streamingBuffer,
    streamingRendered,
    sendMessage,
    stopStreaming,
    setModule,
    newSession
  }
})
