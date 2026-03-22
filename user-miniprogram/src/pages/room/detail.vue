<template>
  <view class="room-detail">
    <view class="room-header" v-if="room">
      <view class="room-image">
        <text class="room-emoji">🏠</text>
      </view>
      <view class="room-info card">
        <view class="info-row">
          <text class="room-name">{{ room.name }}</text>
          <view :class="['status-tag', room.status]">
            {{ statusMap[room.status] }}
          </view>
        </view>
        <view class="info-grid">
          <view class="info-item">
            <text class="label">类型</text>
            <text class="value">{{ typeMap[room.type] }}</text>
          </view>
          <view class="info-item">
            <text class="label">容量</text>
            <text class="value">{{ room.capacity }}人</text>
          </view>
          <view class="info-item">
            <text class="label">价格</text>
            <text class="value price">¥{{ room.hourlyRate }}/小时</text>
          </view>
        </view>
        <view class="description" v-if="room.description">
          <text class="label">描述</text>
          <text class="content">{{ room.description }}</text>
        </view>
      </view>
    </view>

    <view class="action-bar" v-if="room && room.status === 'available'">
      <button class="btn-primary" @click="goToReserve">立即预约</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRoomById } from '@/api/room'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const typeMap = { mahjong: '麻将房', poker: '棋牌房', vip: 'VIP包间' }
const statusMap = { available: '空闲', in_use: '使用中', maintenance: '维护中' }

const room = ref(null)
const roomId = ref('')

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  roomId.value = currentPage.options.id
  fetchRoomDetail()
})

async function fetchRoomDetail() {
  try {
    const res = await getRoomById(roomId.value)
    room.value = res.data
  } catch (error) {
    console.error(error)
  }
}

function goToReserve() {
  if (!userStore.isLoggedIn) {
    uni.showToast({ title: '请先登录', icon: 'none' })
    uni.switchTab({ url: '/pages/my/index' })
    return
  }
  uni.navigateTo({ url: `/pages/reservation/create?roomId=${room.value.id}` })
}
</script>

<style lang="scss" scoped>
.room-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 150rpx;
}

.room-header {
  .room-image {
    height: 400rpx;
    background: linear-gradient(135deg, #667eea, #764ba2);
    display: flex;
    align-items: center;
    justify-content: center;

    .room-emoji {
      font-size: 200rpx;
    }
  }

  .room-info {
    margin: -60rpx 20rpx 0;
    position: relative;
    z-index: 1;

    .info-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 30rpx;

      .room-name {
        font-size: 40rpx;
        font-weight: bold;
        color: #333;
      }

      .status-tag {
        padding: 10rpx 24rpx;
        border-radius: 24rpx;
        font-size: 26rpx;

        &.available { background: #e1f3d8; color: #67c23a; }
        &.in_use { background: #fdf6ec; color: #e6a23c; }
        &.maintenance { background: #fef0f0; color: #f56c6c; }
      }
    }

    .info-grid {
      display: flex;
      justify-content: space-between;
      padding: 30rpx 0;
      border-top: 1rpx solid #eee;
      border-bottom: 1rpx solid #eee;

      .info-item {
        display: flex;
        flex-direction: column;
        align-items: center;

        .label {
          font-size: 24rpx;
          color: #999;
          margin-bottom: 12rpx;
        }

        .value {
          font-size: 30rpx;
          color: #333;

          &.price {
            color: #f56c6c;
            font-weight: bold;
          }
        }
      }
    }

    .description {
      margin-top: 24rpx;

      .label {
        font-size: 26rpx;
        color: #999;
        display: block;
        margin-bottom: 12rpx;
      }

      .content {
        font-size: 28rpx;
        color: #666;
        line-height: 1.6;
      }
    }
  }
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);

  .btn-primary {
    width: 100%;
    height: 88rpx;
    line-height: 88rpx;
    font-size: 32rpx;
  }
}
</style>
