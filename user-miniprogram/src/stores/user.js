import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { wxLogin, getCurrentUser } from '@/api/auth'

// 获取或生成稳定的设备标识（用于模拟微信openid）
export function getDeviceId() {
  let deviceId = uni.getStorageSync('device_id')
  if (!deviceId) {
    // 首次使用，生成唯一标识
    deviceId = 'device_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    uni.setStorageSync('device_id', deviceId)
  }
  return deviceId
}

export const useUserStore = defineStore('user', () => {
  const token = ref(uni.getStorageSync('user_token') || '')
  const userInfo = ref(JSON.parse(uni.getStorageSync('user_info') || '{}'))
  
  const isLoggedIn = computed(() => !!token.value)

  async function login(loginData) {
    const res = await wxLogin(loginData)
    token.value = res.data.token
    userInfo.value = res.data
    uni.setStorageSync('user_token', res.data.token)
    uni.setStorageSync('user_info', JSON.stringify(res.data))
    return res
  }

  async function fetchUserInfo() {
    if (!token.value) return
    try {
      const res = await getCurrentUser()
      userInfo.value = res.data
      uni.setStorageSync('user_info', JSON.stringify(res.data))
    } catch (error) {
      console.error(error)
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    uni.removeStorageSync('user_token')
    uni.removeStorageSync('user_info')
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout
  }
})
