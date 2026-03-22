<template>
  <view class="page-container">
    <!-- 顶部Banner -->
    <view class="banner">
      <view class="banner-decoration"></view>
      <view class="banner-decoration-2"></view>
      <view class="banner-content">
        <text class="banner-subtitle">欢迎光临</text>
        <text class="banner-title">棋牌馆</text>
        <text class="banner-desc">休闲娱乐 · 好友相聚</text>
      </view>
    </view>

    <!-- 功能入口 -->
    <view class="quick-actions card">
      <view class="action-item" @click="goToReservation">
        <view class="action-icon icon-reservation">
          <text class="icon-text">预</text>
        </view>
        <text class="action-text">预约包间</text>
      </view>
      <view class="action-item" @click="goToOrders">
        <view class="action-icon icon-order">
          <text class="icon-text">单</text>
        </view>
        <text class="action-text">我的订单</text>
      </view>
      <view class="action-item" @click="goToProducts">
        <view class="action-icon icon-product">
          <text class="icon-text">购</text>
        </view>
        <text class="action-text">商品购买</text>
      </view>
    </view>

    <!-- 包间列表 -->
    <view class="section">
      <view class="section-header">
        <view class="section-title-wrap">
          <view class="section-title-bar"></view>
          <text class="section-title">包间一览</text>
        </view>
        <view class="refresh-btn" @click="refreshRooms">
          <text class="refresh-icon">↻</text>
          <text class="refresh-text">刷新</text>
        </view>
      </view>

      <view class="room-list" v-if="roomList.length > 0">
        <view 
          class="room-card" 
          v-for="room in roomList" 
          :key="room.id"
          @click="goToRoomDetail(room)"
        >
          <!-- 左侧状态装饰条 -->
          <view :class="['room-status-bar', room.status]"></view>
          
          <view class="room-content">
            <view class="room-header">
              <view class="room-title-wrap">
                <text class="room-name">{{ room.name }}</text>
                <view class="room-type-tag">{{ typeMap[room.type] }}</view>
              </view>
              <view :class="['room-status', room.status]">
                <view class="status-dot"></view>
                <text>{{ statusMap[room.status] }}</text>
              </view>
            </view>
            
            <view class="room-info">
              <view class="info-row">
                <view class="info-item">
                  <text class="info-icon">◎</text>
                  <text class="info-text">容纳 {{ room.capacity }} 人</text>
                </view>
              </view>
              <view class="room-price">
                <text class="price-label">价格</text>
                <view class="price-value">
                  <text class="price-unit">¥</text>
                  <text class="price-number">{{ room.hourlyRate }}</text>
                  <text class="price-suffix">/小时</text>
                </view>
              </view>
            </view>
            
            <view class="room-footer" v-if="room.status === 'available'">
              <button class="reserve-btn" @click.stop="goToReserve(room)">
                <text>立即预约</text>
              </button>
            </view>
          </view>
        </view>
      </view>

      <view class="empty-state" v-else>
        <view class="empty-icon">
          <text>🏠</text>
        </view>
        <text class="empty-text">暂无包间信息</text>
        <text class="empty-desc">请稍后再来查看</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { getRoomStatus } from '@/api/room'
import { getMyOrders } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { onWsMessage, offWsMessage } from '@/utils/websocket'

const userStore = useUserStore()

const typeMap = { mahjong: '麻将房', poker: '棋牌房', vip: 'VIP包间' }
const statusMap = { available: '空闲', in_use: '使用中', maintenance: '维护中' }

const roomList = ref([])

function handleWsRoomUpdate() {
  fetchRooms()
}

onMounted(() => {
  fetchRooms()
  onWsMessage('ROOM_STATUS_CHANGE', handleWsRoomUpdate)
})

onUnmounted(() => {
  offWsMessage('ROOM_STATUS_CHANGE', handleWsRoomUpdate)
})

async function fetchRooms() {
  try {
    const res = await getRoomStatus()
    roomList.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

function refreshRooms() {
  fetchRooms()
  uni.showToast({ title: '已刷新', icon: 'success' })
}

function goToRoomDetail(room) {
  uni.navigateTo({ url: `/pages/room/detail?id=${room.id}` })
}

function goToReserve(room) {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.switchTab({ url: '/pages/my/index' })
    return
  }
  uni.navigateTo({ url: `/pages/reservation/create?roomId=${room.id}` })
}

function goToReservation() {
  uni.switchTab({ url: '/pages/reservation/list' })
}

function goToOrders() {
  uni.switchTab({ url: '/pages/order/list' })
}

async function goToProducts() {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.switchTab({ url: '/pages/my/index' })
    return
  }

  try {
    const res = await getMyOrders()
    const orders = res.data || []
    const targetOrder =
      orders.find(item => item.status === 'in_progress') ||
      orders.find(item => item.status === 'pending_payment')

    if (!targetOrder) {
      uni.showToast({ title: '请先开台后再购买商品', icon: 'none' })
      return
    }

    uni.navigateTo({ url: `/pages/order/products?id=${targetOrder.id}` })
  } catch (error) {
    console.error(error)
  }
}
</script>

<style lang="scss" scoped>
.page-container {
  min-height: 100vh;
  background: $uni-bg-color-page;
  padding-bottom: 40rpx;
}

// Banner 样式
.banner {
  height: 320rpx;
  background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
  padding: 48rpx 40rpx;
  position: relative;
  overflow: hidden;

  .banner-decoration {
    position: absolute;
    width: 400rpx;
    height: 400rpx;
    background: rgba(255, 255, 255, 0.08);
    border-radius: 50%;
    right: -120rpx;
    top: -120rpx;
  }
  
  .banner-decoration-2 {
    position: absolute;
    width: 200rpx;
    height: 200rpx;
    background: rgba(255, 255, 255, 0.05);
    border-radius: 50%;
    right: 100rpx;
    bottom: -60rpx;
  }

  .banner-content {
    position: relative;
    z-index: 1;
    color: #fff;

    .banner-subtitle {
      font-size: 26rpx;
      opacity: 0.85;
      display: block;
      margin-bottom: 8rpx;
      letter-spacing: 2rpx;
    }

    .banner-title {
      font-size: 52rpx;
      font-weight: 700;
      display: block;
      margin-bottom: 16rpx;
      letter-spacing: 4rpx;
    }

    .banner-desc {
      font-size: 26rpx;
      opacity: 0.75;
      letter-spacing: 2rpx;
    }
  }
}

// 快捷入口
.quick-actions {
  display: flex;
  justify-content: space-around;
  margin: -50rpx 24rpx 24rpx;
  position: relative;
  z-index: 10;
  padding: 36rpx 24rpx;

  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    padding: 16rpx 24rpx;
    transition: transform 0.2s ease;
    
    &:active {
      transform: scale(0.95);
    }

    .action-icon {
      width: 96rpx;
      height: 96rpx;
      border-radius: 24rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 16rpx;
      box-shadow: 0 8rpx 20rpx rgba(0, 0, 0, 0.12);

      .icon-text {
        font-size: 36rpx;
        font-weight: 600;
        color: #fff;
      }
      
      &.icon-reservation {
        background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
      }
      
      &.icon-order {
        background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
      }
      
      &.icon-product {
        background: linear-gradient(135deg, #8b5cf6 0%, #a855f7 100%);
      }
    }

    .action-text {
      font-size: 26rpx;
      color: $uni-text-color;
      font-weight: 500;
    }
  }
}

// 区块样式
.section {
  padding: 0 24rpx;

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;

    .section-title-wrap {
      display: flex;
      align-items: center;
      
      .section-title-bar {
        width: 8rpx;
        height: 36rpx;
        background: linear-gradient(180deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
        border-radius: 4rpx;
        margin-right: 16rpx;
      }

      .section-title {
        font-size: 34rpx;
        font-weight: 600;
        color: $uni-text-color;
      }
    }

    .refresh-btn {
      display: flex;
      align-items: center;
      padding: 12rpx 20rpx;
      background: rgba(91, 107, 224, 0.08);
      border-radius: 24rpx;
      
      .refresh-icon {
        font-size: 28rpx;
        color: $uni-color-primary;
        margin-right: 6rpx;
      }
      
      .refresh-text {
        font-size: 24rpx;
        color: $uni-color-primary;
        font-weight: 500;
      }
    }
  }
}

// 包间卡片
.room-card {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  margin-bottom: 20rpx;
  display: flex;
  overflow: hidden;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
  
  &:active {
    transform: scale(0.995);
  }

  .room-status-bar {
    width: 8rpx;
    flex-shrink: 0;
    
    &.available {
      background: linear-gradient(180deg, $uni-color-success 0%, #00D9A5 100%);
    }
    
    &.in_use {
      background: linear-gradient(180deg, $uni-color-warning 0%, #FFB74D 100%);
    }
    
    &.maintenance {
      background: linear-gradient(180deg, $uni-color-error 0%, #FF8A80 100%);
    }
  }

  .room-content {
    flex: 1;
    padding: 28rpx 32rpx;
  }

  .room-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24rpx;

    .room-title-wrap {
      .room-name {
        font-size: 34rpx;
        font-weight: 600;
        color: $uni-text-color;
        display: block;
        margin-bottom: 10rpx;
      }
      
      .room-type-tag {
        display: inline-block;
        font-size: 22rpx;
        color: $uni-color-primary;
        background: rgba(91, 107, 224, 0.1);
        padding: 6rpx 16rpx;
        border-radius: 6rpx;
        font-weight: 500;
      }
    }

    .room-status {
      display: flex;
      align-items: center;
      padding: 10rpx 20rpx;
      border-radius: 24rpx;
      font-size: 24rpx;
      font-weight: 500;
      
      .status-dot {
        width: 12rpx;
        height: 12rpx;
        border-radius: 50%;
        margin-right: 10rpx;
      }

      &.available {
        background: rgba(0, 196, 140, 0.12);
        color: $uni-color-success;
        
        .status-dot {
          background: $uni-color-success;
          box-shadow: 0 0 8rpx rgba(0, 196, 140, 0.5);
        }
      }

      &.in_use {
        background: rgba(255, 152, 0, 0.12);
        color: $uni-color-warning;
        
        .status-dot {
          background: $uni-color-warning;
        }
      }

      &.maintenance {
        background: rgba(255, 107, 107, 0.12);
        color: $uni-color-error;
        
        .status-dot {
          background: $uni-color-error;
        }
      }
    }
  }

  .room-info {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20rpx 0;
    border-top: 1rpx solid $uni-border-color-light;
    
    .info-row {
      .info-item {
        display: flex;
        align-items: center;
        
        .info-icon {
          font-size: 24rpx;
          color: $uni-text-color-grey;
          margin-right: 8rpx;
        }
        
        .info-text {
          font-size: 26rpx;
          color: $uni-text-color-secondary;
        }
      }
    }
    
    .room-price {
      display: flex;
      align-items: baseline;
      
      .price-label {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        margin-right: 12rpx;
      }
      
      .price-value {
        display: flex;
        align-items: baseline;
        color: $uni-color-error;
        font-weight: 600;
        
        .price-unit {
          font-size: 26rpx;
        }
        
        .price-number {
          font-size: 40rpx;
          margin: 0 4rpx;
        }
        
        .price-suffix {
          font-size: 22rpx;
          color: $uni-text-color-grey;
          font-weight: 400;
        }
      }
    }
  }

  .room-footer {
    padding-top: 24rpx;
    display: flex;
    justify-content: flex-end;

    .reserve-btn {
      background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
      color: #fff;
      border: none;
      border-radius: 12rpx;
      padding: 18rpx 40rpx;
      font-size: 28rpx;
      font-weight: 600;
      box-shadow: 0 8rpx 20rpx rgba(91, 107, 224, 0.3);
      
      &:active {
        transform: scale(0.98);
        box-shadow: 0 4rpx 12rpx rgba(91, 107, 224, 0.2);
      }
      
      &::after {
        border: none;
      }
    }
  }
}

// 空状态
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 60rpx;
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  
  .empty-icon {
    width: 160rpx;
    height: 160rpx;
    background: linear-gradient(135deg, rgba(91, 107, 224, 0.1) 0%, rgba(139, 92, 246, 0.1) 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 64rpx;
    margin-bottom: 32rpx;
  }

  .empty-text {
    font-size: 30rpx;
    color: $uni-text-color-secondary;
    margin-bottom: 12rpx;
  }
  
  .empty-desc {
    font-size: 26rpx;
    color: $uni-text-color-grey;
  }
}
</style>
