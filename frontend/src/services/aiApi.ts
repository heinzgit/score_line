import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 300000, // 5 minute timeout for streaming
})

export interface ChatRequest {
  message: string
  history?: { role: 'user' | 'assistant'; content: string }[]
  districtName?: string
  score?: number
  juniorHighName?: string
  year?: number
}

export const aiChatService = {
  /**
   * Send message and receive streaming response via SSE
   */
  streamChat: (request: ChatRequest): EventSource => {
    const params = new URLSearchParams()
    params.append('message', request.message)
    if (request.districtName) params.append('districtName', request.districtName)
    if (request.score) params.append('score', String(request.score))
    if (request.juniorHighName) params.append('juniorHighName', request.juniorHighName)
    if (request.year) params.append('year', String(request.year))

    return new EventSource(`/api/ai/chat/stream?${params.toString()}`)
  },

  /**
   * Non-streaming chat (fallback)
   */
  chat: (request: ChatRequest) =>
    api.post('/ai/chat', request).then(res => res.data),
}