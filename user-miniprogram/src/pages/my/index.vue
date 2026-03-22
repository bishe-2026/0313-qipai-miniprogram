<template>
  <view class="my-page">
    <!-- 用户信息卡片 -->
    <view class="user-card">
      <view class="user-bg">
        <view class="bg-decoration"></view>
        <view class="bg-decoration-2"></view>
      </view>
      <view class="user-content">
        <view v-if="userStore.isLoggedIn" class="user-info">
          <view class="avatar-wrap">
            <image class="avatar" :src="userStore.userInfo.avatar || '/static/default-avatar.png'" mode="aspectFill" />
            <view class="avatar-badge">
              <text>VIP</text>
            </view>
          </view>
          <view class="info-right">
            <text class="nickname">{{ userStore.userInfo.nickname || '用户' }}</text>
            <view class="member-tag">
              <view class="tag-icon">★</view>
              <text>{{ userStore.userInfo.memberLevelName || '普通会员' }}</text>
            </view>
          </view>
        </view>
        <view v-else class="login-box">
          <view class="login-avatar-placeholder">
            <text class="placeholder-icon">?</text>
          </view>
          <text class="login-hint">登录后享受更多会员权益</text>
          <button class="login-btn" @click="handleLogin">
            <text class="btn-icon">◉</text>
            <text>微信一键登录</text>
          </button>
        </view>
      </view>
    </view>

    <!-- 资产卡片 -->
    <view class="asset-card" v-if="userStore.isLoggedIn">
      <view class="asset-item">
        <text class="asset-value">
          <text class="asset-unit">¥</text>{{ userStore.userInfo.balance || '0.00' }}
        </text>
        <text class="asset-label">余额</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item">
        <text class="asset-value">{{ userStore.userInfo.points || 0 }}</text>
        <text class="asset-label">积分</text>
      </view>
      <view class="asset-divider"></view>
      <view class="asset-item">
        <text class="asset-value highlight">{{ (userStore.userInfo.discount * 100).toFixed(0) || 100 }}%</text>
        <text class="asset-label">折扣</text>
      </view>
    </view>

    <!-- 菜单列表 -->
    <view class="menu-section">
      <view class="menu-list">
        <view class="menu-item" @click="goToReservations">
          <view class="menu-left">
            <view class="menu-icon icon-reservation">
              <text>预</text>
            </view>
            <view class="menu-content">
              <text class="menu-text">我的预约</text>
              <text class="menu-desc">查看预约记录</text>
            </view>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="goToOrders">
          <view class="menu-left">
            <view class="menu-icon icon-order">
              <text>单</text>
            </view>
            <view class="menu-content">
              <text class="menu-text">我的订单</text>
              <text class="menu-desc">查看消费记录</text>
            </view>
          </view>
          <text class="menu-arrow">›</text>
        </view>
        <view class="menu-item" @click="handleRecharge" v-if="userStore.isLoggedIn">
          <view class="menu-left">
            <view class="menu-icon icon-recharge">
              <text>充</text>
            </view>
            <view class="menu-content">
              <text class="menu-text">账户充值</text>
              <text class="menu-desc">余额充值享优惠</text>
            </view>
          </view>
          <text class="menu-arrow">›</text>
        </view>
      </view>
    </view>

    <!-- 退出登录 -->
    <view class="logout-box" v-if="userStore.isLoggedIn">
      <button class="logout-btn" @click="handleLogout">
        <text>退出登录</text>
      </button>
    </view>

    <!-- 充值弹窗 -->
    <view class="popup-mask" v-if="showRechargePopup" @click="closeRechargePopup">
      <view class="popup-content" @click.stop>
        <view class="popup-close" @click="closeRechargePopup">×</view>
        <view class="popup-header">
          <text class="popup-title">账户充值</text>
          <text class="popup-subtitle">选择充值金额</text>
        </view>
        <view class="recharge-options">
          <view 
            v-for="amount in rechargeAmounts" 
            :key="amount"
            :class="['recharge-item', selectedAmount === amount ? 'active' : '']"
            @click="selectedAmount = amount"
          >
            <text class="amount-unit">¥</text>
            <text class="amount-value">{{ amount }}</text>
          </view>
        </view>
        <button class="recharge-confirm" @click="confirmRecharge">
          <text>确认充值</text>
        </button>
      </view>
    </view>

    <!-- 登录弹窗 -->
    <view class="popup-mask" v-if="showLoginPopup" @click="closeLoginPopup">
      <view class="popup-content login-popup" @click.stop>
        <view class="popup-close" @click="closeLoginPopup">×</view>
        <view class="popup-header">
          <text class="popup-title">设置个人信息</text>
          <text class="popup-subtitle">完善信息后即可登录</text>
        </view>
        
        <!-- 头像选择 -->
        <view class="avatar-selector">
          <!-- #ifdef MP-WEIXIN -->
          <button 
            class="avatar-btn"
            open-type="chooseAvatar" 
            @chooseavatar="onChooseAvatar"
          >
            <image 
              class="avatar-preview" 
              :src="loginForm.avatar || '/static/default-avatar.png'" 
              mode="aspectFill" 
            />
          </button>
          <!-- #endif -->
          <!-- #ifndef MP-WEIXIN -->
          <view class="avatar-btn" @click="chooseAvatarH5">
            <image 
              class="avatar-preview" 
              :src="loginForm.avatar || '/static/default-avatar.png'" 
              mode="aspectFill" 
            />
          </view>
          <!-- #endif -->
          <text class="avatar-tip">点击选择头像</text>
        </view>
        
        <!-- 昵称输入 -->
        <view class="nickname-input-wrap">
          <text class="input-label">昵称</text>
          <input 
            class="nickname-input"
            type="text"
            v-model="loginForm.nickname"
            placeholder="请输入昵称"
            maxlength="20"
          />
        </view>
        
        <button 
          class="login-confirm" 
          :disabled="!loginForm.nickname.trim()"
          @click="confirmLogin"
        >
          <text>确认登录</text>
        </button>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useUserStore, getDeviceId } from '@/stores/user'
import { recharge } from '@/api/user'

const userStore = useUserStore()

// 充值弹窗相关
const showRechargePopup = ref(false)
const rechargeAmounts = [50, 100, 200, 500]
const selectedAmount = ref(100)

// 登录弹窗相关
const showLoginPopup = ref(false)
const loginForm = reactive({
  nickname: '',
  avatar: ''
})

// 显示登录表单
function showLoginForm() {
  // 重置表单
  loginForm.nickname = ''
  loginForm.avatar = ''
  showLoginPopup.value = true
}

// 一键登录：优先静默登录（同设备不重复注册），必要时再弹出完善信息
async function handleLogin() {
  try {
    uni.showLoading({ title: '登录中...' })
    const deviceId = getDeviceId()

    // 先用稳定 deviceId 静默登录（不强制昵称/头像）
    await userStore.login({
      code: deviceId,
      gender: 0
    })

    uni.hideLoading()
    uni.showToast({ title: '登录成功', icon: 'success' })

    // 如果资料不完整，再引导完善（避免每次都要求重新填写）
    const nickname = (userStore.userInfo?.nickname || '').trim()
    const avatar = (userStore.userInfo?.avatar || '').trim()
    const needCompleteProfile = !nickname || nickname === '微信用户' || !avatar

    if (needCompleteProfile) {
      loginForm.nickname = nickname && nickname !== '微信用户' ? nickname : ''
      loginForm.avatar = avatar || ''
      showLoginPopup.value = true
    }
  } catch (error) {
    uni.hideLoading()
    console.error(error)
    // 兜底：如果静默登录失败，再走原来的“填写资料后登录”
    showLoginForm()
  }
}

// 关闭登录弹窗
function closeLoginPopup() {
  showLoginPopup.value = false
}

// 微信小程序：通过 open-type="chooseAvatar" 获取头像
function onChooseAvatar(e) {
  const avatarUrl = e.detail.avatarUrl
  if (avatarUrl) {
    loginForm.avatar = avatarUrl
  }
}

// H5/其他平台：从相册选择头像
function chooseAvatarH5() {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      loginForm.avatar = res.tempFilePaths[0]
    }
  })
}

// 确认登录
async function confirmLogin() {
  if (!loginForm.nickname.trim()) {
    uni.showToast({ title: '请输入昵称', icon: 'none' })
    return
  }
  
  try {
    uni.showLoading({ title: '登录中...' })
    
    // 使用设备ID作为稳定标识
    const deviceId = getDeviceId()
    
    await userStore.login({
      code: deviceId,
      nickname: loginForm.nickname.trim(),
      avatar: loginForm.avatar || '',
      gender: 0
    })
    
    uni.hideLoading()
    closeLoginPopup()
    uni.showToast({ title: '登录成功', icon: 'success' })
  } catch (error) {
    uni.hideLoading()
    console.error(error)
    uni.showToast({ title: '登录失败', icon: 'none' })
  }
}

function handleLogout() {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
        uni.showToast({ title: '已退出', icon: 'success' })
      }
    }
  })
}

function goToReservations() {
  uni.switchTab({ url: '/pages/reservation/list' })
}

function goToOrders() {
  uni.switchTab({ url: '/pages/order/list' })
}

function handleRecharge() {
  showRechargePopup.value = true
}

function closeRechargePopup() {
  showRechargePopup.value = false
}

async function confirmRecharge() {
  try {
    if (!selectedAmount.value) {
      uni.showToast({ title: '请选择充值金额', icon: 'none' })
      return
    }

    uni.showLoading({ title: '充值中...' })

    await recharge(selectedAmount.value)
    await userStore.fetchUserInfo()

    uni.hideLoading()
    closeRechargePopup()
    uni.showToast({ title: '充值成功', icon: 'success' })
  } catch (error) {
    uni.hideLoading()
    console.error(error)
    uni.showToast({ title: error?.message || '充值失败', icon: 'none' })
  }
}
</script>

<style lang="scss" scoped>
.my-page {
  min-height: 100vh;
  background: $uni-bg-color-page;
}

.user-card {
  position: relative;
  padding-bottom: 32rpx;

  .user-bg {
    height: 320rpx;
    background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
    position: relative;
    overflow: hidden;
    
    .bg-decoration {
      position: absolute;
      width: 400rpx;
      height: 400rpx;
      background: rgba(255, 255, 255, 0.08);
      border-radius: 50%;
      right: -100rpx;
      top: -100rpx;
    }
    
    .bg-decoration-2 {
      position: absolute;
      width: 200rpx;
      height: 200rpx;
      background: rgba(255, 255, 255, 0.05);
      border-radius: 50%;
      left: -50rpx;
      bottom: -50rpx;
    }
  }

  .user-content {
    position: relative;
    margin-top: -100rpx;
    padding: 0 24rpx;
  }

  .user-info {
    display: flex;
    align-items: center;
    background: $uni-bg-color;
    border-radius: $uni-border-radius-lg;
    padding: 36rpx;
    box-shadow: 
      0 4rpx 16rpx rgba(0, 0, 0, 0.06),
      0 12rpx 32rpx rgba(0, 0, 0, 0.08);

    .avatar-wrap {
      position: relative;
      margin-right: 28rpx;
      
      .avatar {
        width: 128rpx;
        height: 128rpx;
        border-radius: 50%;
        border: 4rpx solid #fff;
        box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.1);
        background: $uni-bg-color-grey;
      }
      
      .avatar-badge {
        position: absolute;
        bottom: -4rpx;
        right: -4rpx;
        background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
        padding: 4rpx 12rpx;
        border-radius: 12rpx;
        font-size: 18rpx;
        color: #fff;
        font-weight: 600;
        box-shadow: 0 4rpx 8rpx rgba(255, 165, 0, 0.3);
      }
    }

    .info-right {
      flex: 1;
      
      .nickname {
        font-size: 38rpx;
        font-weight: 600;
        color: $uni-text-color;
        display: block;
        margin-bottom: 16rpx;
      }

      .member-tag {
        display: inline-flex;
        align-items: center;
        padding: 10rpx 20rpx;
        background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
        border-radius: 24rpx;
        color: #fff;
        font-size: 24rpx;
        font-weight: 500;
        
        .tag-icon {
          margin-right: 6rpx;
          font-size: 22rpx;
        }
      }
    }
  }

  .login-box {
    background: $uni-bg-color;
    border-radius: $uni-border-radius-lg;
    padding: 60rpx 40rpx;
    box-shadow: 
      0 4rpx 16rpx rgba(0, 0, 0, 0.06),
      0 12rpx 32rpx rgba(0, 0, 0, 0.08);
    text-align: center;
    
    .login-avatar-placeholder {
      width: 120rpx;
      height: 120rpx;
      background: linear-gradient(135deg, rgba(91, 107, 224, 0.1) 0%, rgba(139, 92, 246, 0.1) 100%);
      border-radius: 50%;
      margin: 0 auto 24rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      
      .placeholder-icon {
        font-size: 48rpx;
        color: $uni-color-primary;
        font-weight: 600;
      }
    }
    
    .login-hint {
      font-size: 26rpx;
      color: $uni-text-color-grey;
      display: block;
      margin-bottom: 32rpx;
    }

    .login-btn {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
      color: #fff;
      border: none;
      border-radius: 48rpx;
      font-size: 32rpx;
      font-weight: 600;
      padding: 0 60rpx;
      height: 96rpx;
      box-shadow: 0 8rpx 24rpx rgba(91, 107, 224, 0.3);
      
      .btn-icon {
        margin-right: 12rpx;
        font-size: 28rpx;
      }
      
      &::after {
        border: none;
      }
    }
  }
}

.asset-card {
  display: flex;
  justify-content: space-around;
  align-items: center;
  margin: 24rpx;
  padding: 36rpx 24rpx;
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);

  .asset-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    flex: 1;

    .asset-value {
      font-size: 40rpx;
      font-weight: 700;
      color: $uni-text-color;
      margin-bottom: 12rpx;
      
      .asset-unit {
        font-size: 26rpx;
        font-weight: 500;
      }
      
      &.highlight {
        color: $uni-color-success;
      }
    }

    .asset-label {
      font-size: 24rpx;
      color: $uni-text-color-grey;
    }
  }

  .asset-divider {
    width: 1rpx;
    height: 64rpx;
    background: $uni-border-color-light;
  }
}

.menu-section {
  padding: 0 24rpx;
}

.menu-list {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  padding: 8rpx 32rpx;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);

  .menu-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 28rpx 0;
    border-bottom: 1rpx solid $uni-border-color-light;
    transition: background 0.2s ease;

    &:last-child {
      border-bottom: none;
    }
    
    &:active {
      background: $uni-bg-color-grey;
      margin: 0 -32rpx;
      padding-left: 32rpx;
      padding-right: 32rpx;
    }

    .menu-left {
      display: flex;
      align-items: center;

      .menu-icon {
        width: 72rpx;
        height: 72rpx;
        border-radius: $uni-border-radius-base;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 24rpx;
        font-size: 28rpx;
        font-weight: 600;
        color: #fff;
        
        &.icon-reservation {
          background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
        }
        
        &.icon-order {
          background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
        }
        
        &.icon-recharge {
          background: linear-gradient(135deg, $uni-color-success 0%, #00D9A5 100%);
        }
      }
      
      .menu-content {
        .menu-text {
          font-size: 30rpx;
          font-weight: 500;
          color: $uni-text-color;
          display: block;
          margin-bottom: 6rpx;
        }
        
        .menu-desc {
          font-size: 24rpx;
          color: $uni-text-color-grey;
        }
      }
    }

    .menu-arrow {
      font-size: 32rpx;
      color: $uni-text-color-grey;
      font-weight: 300;
    }
  }
}

.logout-box {
  padding: 48rpx 24rpx;

  .logout-btn {
    background: $uni-bg-color;
    color: $uni-color-error;
    border: 2rpx solid rgba(255, 107, 107, 0.3);
    border-radius: 48rpx;
    font-size: 30rpx;
    font-weight: 500;
    height: 88rpx;
    line-height: 88rpx;
    
    &:active {
      background: rgba(255, 107, 107, 0.05);
    }
    
    &::after {
      border: none;
    }
  }
}

// 弹窗遮罩
.popup-mask {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.popup-content {
  position: relative;
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  padding: 48rpx 40rpx;
  width: 620rpx;
  
  .popup-close {
    position: absolute;
    top: 20rpx;
    right: 24rpx;
    width: 48rpx;
    height: 48rpx;
    font-size: 40rpx;
    color: $uni-text-color-grey;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &:active {
      color: $uni-text-color;
    }
  }

  .popup-header {
    text-align: center;
    margin-bottom: 40rpx;
    
    .popup-title {
      font-size: 36rpx;
      font-weight: 600;
      color: $uni-text-color;
      display: block;
      margin-bottom: 12rpx;
    }
    
    .popup-subtitle {
      font-size: 26rpx;
      color: $uni-text-color-grey;
    }
  }

  .recharge-options {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 24rpx;
    margin-bottom: 48rpx;

    .recharge-item {
      padding: 32rpx 0;
      border: 2rpx solid $uni-border-color;
      border-radius: $uni-border-radius-base;
      text-align: center;
      transition: all 0.2s ease;
      background: $uni-bg-color;
      display: flex;
      align-items: baseline;
      justify-content: center;

      &.active {
        border-color: $uni-color-primary;
        background: rgba(91, 107, 224, 0.08);
        box-shadow: 0 4rpx 16rpx rgba(91, 107, 224, 0.15);
      }
      
      &:active {
        transform: scale(0.98);
      }
      
      .amount-unit {
        font-size: 28rpx;
        color: $uni-text-color-secondary;
        font-weight: 500;
        margin-right: 4rpx;
      }

      .amount-value {
        font-size: 40rpx;
        font-weight: 700;
        color: $uni-text-color;
      }
    }
  }

  .recharge-confirm {
    width: 100%;
    height: 96rpx;
    background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
    color: #fff;
    border: none;
    border-radius: $uni-border-radius-base;
    font-size: 32rpx;
    font-weight: 600;
    box-shadow: 0 8rpx 24rpx rgba(91, 107, 224, 0.3);
    
    &::after {
      border: none;
    }
  }
}

// 登录弹窗样式
.login-popup {
  .avatar-selector {
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 40rpx;
    
    .avatar-btn {
      padding: 0;
      margin: 0;
      background: transparent;
      border: none;
      line-height: 1;
      
      &::after {
        border: none;
      }
    }
    
    .avatar-preview {
      width: 160rpx;
      height: 160rpx;
      border-radius: 50%;
      background: $uni-bg-color-grey;
      margin-bottom: 16rpx;
      border: 4rpx solid $uni-border-color;
    }
    
    .avatar-tip {
      font-size: 24rpx;
      color: $uni-color-primary;
    }
  }
  
  .nickname-input-wrap {
    margin-bottom: 40rpx;
    
    .input-label {
      font-size: 28rpx;
      color: $uni-text-color;
      font-weight: 500;
      display: block;
      margin-bottom: 16rpx;
    }
    
    .nickname-input {
      width: 100%;
      height: 88rpx;
      padding: 0 24rpx;
      background: $uni-bg-color-grey;
      border-radius: $uni-border-radius-base;
      font-size: 30rpx;
      color: $uni-text-color;
      box-sizing: border-box;
    }
  }
  
  .login-confirm {
    width: 100%;
    height: 96rpx;
    background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
    color: #fff;
    border: none;
    border-radius: $uni-border-radius-base;
    font-size: 32rpx;
    font-weight: 600;
    box-shadow: 0 8rpx 24rpx rgba(91, 107, 224, 0.3);
    
    &:disabled {
      background: $uni-text-color-grey;
      box-shadow: none;
    }
    
    &::after {
      border: none;
    }
  }
}
</style>
