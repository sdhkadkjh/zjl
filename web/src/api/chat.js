const API_BASE = '/api'

/**
 * 基于 Flux 的流式聊天接口
 * 使用 fetch + ReadableStream 读取 SSE 事件流
 */
export function chatWithSSE(sessionId, message, module, { onMessage, onDone, onError }) {
  const params = new URLSearchParams({
    sessionId,
    message,
    module: module || 'general'
  })

  const url = `${API_BASE}/chat/stream?${params}`

  const controller = new AbortController()

  fetch(url, { signal: controller.signal })
    .then(response => {
      const reader = response.body.getReader()
      const decoder = new TextDecoder()

      function read() {
        reader.read().then(({ done, value }) => {
          if (done) {
            onDone && onDone()
            return
          }

          const text = decoder.decode(value, { stream: true })
          // SSE 数据格式：data:内容\n\n，解析出内容部分
          const lines = text.split('\n')
          for (const line of lines) {
            if (line.startsWith('data:')) {
              const data = line.substring(5)
              if (data.trim() && data.trim() !== '[DONE]') {
                onMessage && onMessage(data)
              }
            }
          }

          read()
        }).catch(err => {
          if (err.name !== 'AbortError') {
            onError && onError(err.message)
          }
        })
      }

      read()
    })
    .catch(err => {
      if (err.name !== 'AbortError') {
        onError && onError(err.message)
      }
    })

  return controller
}
