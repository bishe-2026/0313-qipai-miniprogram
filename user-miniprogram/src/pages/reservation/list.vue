<template>
  <view class="reservation-list">
    <view v-if="reservations.length > 0" class="list-container">
      <view class="reservation-card" v-for="item in reservations" :key="item.id">
        <!-- 左侧状态装饰条 -->
        <view :class="['status-bar', item.status]"></view>
        
        <view class="card-content">
          <view class="card-header">
            <view class="room-info">
              <text class="room-name">{{ item.room?.name }}</text>
            </view>
            <view :class="['status-tag', item.status]">
              <view class="status-dot"></view>
              <text>{{ statusMap[item.status] }}</text>
            </view>
          </view>
          
          <view class="card-body">
            <view class="time-info">
              <view class="time-item">
                <view class="time-icon">▷</view>
                <view class="time-content">
                  <text class="time-label">开始时间</text>
                  <text class="time-value">{{ formatDateTime(item.startTime) }}</text>
                </view>
              </view>
              <view class="time-item">
                <view class="time-icon">□</view>
                <view class="time-content">
                  <text class="time-label">结束时间</text>
                  <text class="time-value">{{ formatDateTime(item.endTime) }}</text>
                </view>
              </view>
            </view>
            <view class="remark-row" v-if="item.remark">
              <text class="remark-label">备注：</text>
              <text class="remark-value">{{ item.remark }}</text>
            </view>
          </view>

          <view class="card-footer" v-if="['pending', 'confirmed'].includes(item.status)">
            <button class="btn-cancel" @click="handleCancel(item)">
              <text>取消预约</text>
            </button>
            <button 
              v-if="item.status === 'confirmed'" 
              class="btn-primary-action" 
              @click="handleStartOrder(item)"
            >
              <text>立即开台</text>
            </button>
          </view>
        </view>
      </view>
    </view>

    <view class="empty-state" v-else>
      <view class="empty-icon">
        <text>📅</text>
      </view>
      <text class="empty-text">暂无预约记录</text>
      <text class="empty-desc">去首页预约包间吧</text>
      <button class="empty-btn" @click="goToIndex">
        <text>去预约</text>
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyReservations, cancelReservation } from '@/api/reservation'
import { createOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const statusMap = {
  pending: '待确认',
  confirmed: '已确认',
  completed: '已完成',
  cancelled: '已取消'
}

const reservations = ref([])

// tab 页会缓存，onMounted 只触发一次；用 onShow 保证每次进入页面都刷新列表
onShow(() => {
  if (userStore.isLoggedIn) fetchReservations()
})

async function fetchReservations() {
  try {
    const res = await getMyReservations()
    reservations.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function handleCancel(item) {
  uni.showModal({
    title: '提示',
    content: '确定要取消该预约吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          await cancelReservation(item.id)
          uni.showToast({ title: '已取消', icon: 'success' })
          fetchReservations()
        } catch (error) {
          console.error(error)
        }
      }
    }
  })
}

async function handleStartOrder(item) {
  uni.showModal({
    title: '提示',
    content: '确定要开始使用该包间吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '开台中...' })
          await createOrder({
            roomId: item.roomId,
            reservationId: item.id
          })
          uni.hideLoading()
          uni.showToast({ title: '开台成功', icon: 'success' })
          setTimeout(() => {
            uni.switchTab({ url: '/pages/order/list' })
          }, 1500)
        } catch (error) {
          uni.hideLoading()
          console.error(error)
        }
      }
    }
  })
}

function goToIndex() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
.reservation-list {
  min-height: 100vh;
  background: $uni-bg-color-page;
  padding: 24rpx;
}

.list-container {
  // 列表容器
}

.reservation-card {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  margin-bottom: 24rpx;
  display: flex;
  overflow: hidden;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);
  
  .status-bar {
    width: 8rpx;
    flex-shrink: 0;
    
    &.pending {
      background: linear-gradient(180deg, $uni-color-warning 0%, #FFB74D 100%);
    }
    
    &.confirmed {
      background: linear-gradient(180deg, $uni-color-info 0%, #64B5F6 100%);
    }
    
    &.completed {
      background: linear-gradient(180deg, $uni-color-success 0%, #00D9A5 100%);
    }
    
    &.cancelled {
      background: linear-gradient(180deg, #9CA3AF 0%, #D1D5DB 100%);
    }
  }
  
  .card-content {
    flex: 1;
    padding: 28rpx 32rpx;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;

    .room-info {
      .room-name {
        font-size: 34rpx;
        font-weight: 600;
        color: $uni-text-color;
      }
    }

    .status-tag {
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

      &.pending {
        background: rgba(255, 152, 0, 0.12);
        color: $uni-color-warning;
        
        .status-dot {
          background: $uni-color-warning;
        }
      }
      
      &.confirmed {
        background: rgba(59, 130, 246, 0.12);
        color: $uni-color-info;
        
        .status-dot {
          background: $uni-color-info;
          box-shadow: 0 0 8rpx rgba(59, 130, 246, 0.5);
        }
      }
      
      &.completed {
        background: rgba(0, 196, 140, 0.12);
        color: $uni-color-success;
        
        .status-dot {
          background: $uni-color-success;
        }
      }
      
      &.cancelled {
        background: $uni-bg-color-grey;
        color: $uni-text-color-grey;
        
        .status-dot {
          background: $uni-text-color-grey;
        }
      }
    }
  }

  .card-body {
    .time-info {
      background: $uni-bg-color-grey;
      border-radius: $uni-border-radius-base;
      padding: 20rpx 24rpx;
      margin-bottom: 20rpx;
      
      .time-item {
        display: flex;
        align-items: center;
        
        &:first-child {
          margin-bottom: 16rpx;
          padding-bottom: 16rpx;
          border-bottom: 1rpx dashed $uni-border-color;
        }
        
        .time-icon {
          width: 40rpx;
          height: 40rpx;
          background: $uni-bg-color;
          border-radius: 8rpx;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 20rpx;
          color: $uni-color-primary;
          margin-right: 16rpx;
        }
        
        .time-content {
          .time-label {
            font-size: 22rpx;
            color: $uni-text-color-grey;
            display: block;
            margin-bottom: 4rpx;
          }
          
          .time-value {
            font-size: 28rpx;
            color: $uni-text-color;
            font-weight: 500;
          }
        }
      }
    }
    
    .remark-row {
      display: flex;
      font-size: 26rpx;
      
      .remark-label {
        color: $uni-text-color-grey;
        flex-shrink: 0;
      }
      
      .remark-value {
        color: $uni-text-color-secondary;
      }
    }
  }

  .card-footer {
    display: flex;
    justify-content: flex-end;
    gap: 20rpx;
    padding-top: 24rpx;
    border-top: 1rpx solid $uni-border-color-light;
    margin-top: 24rpx;

    .btn-cancel {
      background: $uni-bg-color;
      color: $uni-text-color-secondary;
      border: 2rpx solid $uni-border-color;
      border-radius: 12rpx;
      font-size: 26rpx;
      font-weight: 500;
      padding: 16rpx 32rpx;
      
      &:active {
        background: $uni-bg-color-grey;
      }
      
      &::after {
        border: none;
      }
    }
    
    .btn-primary-action {
      background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
      color: #fff;
      border: none;
      border-radius: 12rpx;
      font-size: 26rpx;
      font-weight: 600;
      padding: 16rpx 32rpx;
      box-shadow: 0 6rpx 16rpx rgba(91, 107, 224, 0.3);
      
      &:active {
        transform: scale(0.98);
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
    margin-bottom: 40rpx;
  }
  
  .empty-btn {
    background: linear-gradient(135deg, $uni-color-primary 0%, $uni-color-primary-light 100%);
    color: #fff;
    border: none;
    border-radius: 24rpx;
    font-size: 28rpx;
    font-weight: 600;
    padding: 20rpx 48rpx;
    box-shadow: 0 8rpx 20rpx rgba(91, 107, 224, 0.3);
    
    &::after {
      border: none;
    }
  }
}
</style>
