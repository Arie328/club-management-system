class WebSocketService {
  constructor() {
    this.ws = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.listeners = {}
  }

  connect(url) {
    if (this.ws) {
      this.disconnect()
    }

    try {
      this.ws = new WebSocket(url)

      this.ws.onopen = () => {
        this.reconnectAttempts = 0
        this.emit('connected', { type: 'connected', timestamp: Date.now() })
      }

      this.ws.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          this.emit('message', data)
          if (data.type) {
            this.emit(data.type, data.payload || data)
          }
        } catch (e) {
          this.emit('message', event.data)
        }
      }

      this.ws.onclose = () => {
        this.emit('disconnected', { type: 'disconnected' })
        if (this.reconnectAttempts < this.maxReconnectAttempts) {
          this.reconnectAttempts++
          setTimeout(() => this.connect(url), 1000 * this.reconnectAttempts)
        }
      }

      this.ws.onerror = (error) => {
        this.emit('error', error)
        this.ws.close()
      }
    } catch (error) {
      console.error('WebSocket connection failed:', error)
    }
  }

  disconnect() {
    if (this.ws) {
      this.ws.close()
      this.ws = null
    }
  }

  send(type, payload) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify({ type, payload }))
    }
  }

  on(event, callback) {
    if (!this.listeners[event]) {
      this.listeners[event] = []
    }
    this.listeners[event].push(callback)
  }

  off(event, callback) {
    if (this.listeners[event]) {
      this.listeners[event] = this.listeners[event].filter(cb => cb !== callback)
    }
  }

  emit(event, data) {
    if (this.listeners[event]) {
      this.listeners[event].forEach(cb => {
        try {
          cb(data)
        } catch (e) {
          console.error('WebSocket listener error:', e)
        }
      })
    }
  }

  isConnected() {
    return this.ws && this.ws.readyState === WebSocket.OPEN
  }
}

export const webSocketService = new WebSocketService()
