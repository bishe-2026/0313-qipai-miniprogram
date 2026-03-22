const WS_URL = `${location.protocol === 'https:' ? 'wss' : 'ws'}://${location.host}/ws/notify`

const listeners = new Map()
let ws = null
let reconnectTimer = null
let heartbeatTimer = null
const RECONNECT_INTERVAL = 3000
const HEARTBEAT_INTERVAL = 30000

function connect() {
  if (ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING)) {
    return
  }

  ws = new WebSocket(WS_URL)

  ws.onopen = () => {
    console.log('[WebSocket] connected')
    clearReconnectTimer()
    startHeartbeat()
  }

  ws.onmessage = (event) => {
    const data = event.data
    if (data === 'pong') return

    try {
      const msg = JSON.parse(data)
      const callbacks = listeners.get(msg.type)
      if (callbacks) {
        callbacks.forEach(cb => cb(msg))
      }
      const allCallbacks = listeners.get('*')
      if (allCallbacks) {
        allCallbacks.forEach(cb => cb(msg))
      }
    } catch (e) {
      console.warn('[WebSocket] invalid message:', data)
    }
  }

  ws.onclose = () => {
    console.log('[WebSocket] disconnected, will reconnect...')
    stopHeartbeat()
    scheduleReconnect()
  }

  ws.onerror = (err) => {
    console.error('[WebSocket] error:', err)
  }
}

function scheduleReconnect() {
  clearReconnectTimer()
  reconnectTimer = setTimeout(() => {
    connect()
  }, RECONNECT_INTERVAL)
}

function clearReconnectTimer() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
}

function startHeartbeat() {
  stopHeartbeat()
  heartbeatTimer = setInterval(() => {
    if (ws && ws.readyState === WebSocket.OPEN) {
      ws.send('ping')
    }
  }, HEARTBEAT_INTERVAL)
}

function stopHeartbeat() {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }
}

export function onMessage(type, callback) {
  if (!listeners.has(type)) {
    listeners.set(type, new Set())
  }
  listeners.get(type).add(callback)
}

export function offMessage(type, callback) {
  const callbacks = listeners.get(type)
  if (callbacks) {
    callbacks.delete(callback)
    if (callbacks.size === 0) {
      listeners.delete(type)
    }
  }
}

export function initWebSocket() {
  connect()
}

export function closeWebSocket() {
  clearReconnectTimer()
  stopHeartbeat()
  if (ws) {
    ws.close()
    ws = null
  }
}
