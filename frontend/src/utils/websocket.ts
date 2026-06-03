// src/utils/websocket.ts
import SockJS from 'sockjs-client'
import { Stomp, type Client as StompClient } from 'stompjs/lib/stomp.js'

export const getWebSocketEndpoint = () => import.meta.env.VITE_WS_URL || '/ws'

class WebSocketService {
  private stompClient: StompClient | null = null
  private connected = false

  connect(onMessage: (message: any) => void) {
    if (this.connected) return

    const socket = new SockJS(getWebSocketEndpoint())
    this.stompClient = Stomp.over(socket)
    this.stompClient.debug = () => {}

    this.stompClient.connect(
      {},
      (frame: any) => {
        this.connected = true

        // 订阅文章日志频道
        this.stompClient?.subscribe('/topic/article-logs', (message) => {
          const log = JSON.parse(message.body)
          onMessage(log)
        })
      },
      (error: any) => {
        console.error('WebSocket 连接失败:', error)
        this.connected = false
        // 5秒后重连
        setTimeout(() => this.connect(onMessage), 5000)
      }
    )
  }

  disconnect() {
    if (this.stompClient) {
      this.stompClient.disconnect(() => {
        this.connected = false
      })
    }
  }
}

export default new WebSocketService()
