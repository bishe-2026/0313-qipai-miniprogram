<template>
  <router-view />
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { initWebSocket, closeWebSocket } from '@/utils/websocket'

onMounted(() => {
  initWebSocket()
})

onUnmounted(() => {
  closeWebSocket()
})
</script>

<style>
html, body, #app {
  height: 100%;
  margin: 0;
  padding: 0;
}
</style>
