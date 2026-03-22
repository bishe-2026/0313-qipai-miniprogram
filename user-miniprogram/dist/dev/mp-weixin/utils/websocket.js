"use strict";
const common_vendor = require("../common/vendor.js");
const WS_URL = "ws://localhost:8080/ws/notify";
const listeners = /* @__PURE__ */ new Map();
let socketTask = null;
let reconnectTimer = null;
let heartbeatTimer = null;
let isConnecting = false;
const RECONNECT_INTERVAL = 3e3;
const HEARTBEAT_INTERVAL = 3e4;
function connect() {
  if (isConnecting || socketTask && socketTask.readyState === 1) {
    return;
  }
  isConnecting = true;
  socketTask = common_vendor.index.connectSocket({
    url: WS_URL,
    complete: () => {
      isConnecting = false;
    }
  });
  socketTask.onOpen(() => {
    console.log("[WebSocket] connected");
    clearReconnectTimer();
    startHeartbeat();
  });
  socketTask.onMessage((res) => {
    const data = res.data;
    if (data === "pong")
      return;
    try {
      const msg = JSON.parse(data);
      const callbacks = listeners.get(msg.type);
      if (callbacks) {
        callbacks.forEach((cb) => cb(msg));
      }
      const allCallbacks = listeners.get("*");
      if (allCallbacks) {
        allCallbacks.forEach((cb) => cb(msg));
      }
    } catch (e) {
      console.warn("[WebSocket] invalid message:", data);
    }
  });
  socketTask.onClose(() => {
    console.log("[WebSocket] disconnected, will reconnect...");
    socketTask = null;
    stopHeartbeat();
    scheduleReconnect();
  });
  socketTask.onError((err) => {
    console.error("[WebSocket] error:", err);
    socketTask = null;
  });
}
function scheduleReconnect() {
  clearReconnectTimer();
  reconnectTimer = setTimeout(() => {
    connect();
  }, RECONNECT_INTERVAL);
}
function clearReconnectTimer() {
  if (reconnectTimer) {
    clearTimeout(reconnectTimer);
    reconnectTimer = null;
  }
}
function startHeartbeat() {
  stopHeartbeat();
  heartbeatTimer = setInterval(() => {
    if (socketTask) {
      socketTask.send({ data: "ping" });
    }
  }, HEARTBEAT_INTERVAL);
}
function stopHeartbeat() {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer);
    heartbeatTimer = null;
  }
}
function onWsMessage(type, callback) {
  if (!listeners.has(type)) {
    listeners.set(type, /* @__PURE__ */ new Set());
  }
  listeners.get(type).add(callback);
}
function offWsMessage(type, callback) {
  const callbacks = listeners.get(type);
  if (callbacks) {
    callbacks.delete(callback);
    if (callbacks.size === 0) {
      listeners.delete(type);
    }
  }
}
function initWebSocket() {
  connect();
}
function closeWebSocket() {
  clearReconnectTimer();
  stopHeartbeat();
  if (socketTask) {
    socketTask.close();
    socketTask = null;
  }
}
exports.closeWebSocket = closeWebSocket;
exports.initWebSocket = initWebSocket;
exports.offWsMessage = offWsMessage;
exports.onWsMessage = onWsMessage;
