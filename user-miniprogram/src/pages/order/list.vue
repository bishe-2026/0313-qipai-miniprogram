<template>
  <view class="order-list">
    <view v-if="orders.length > 0" class="list-container">
      <view class="order-card" v-for="item in orders" :key="item.id" @click="goToDetail(item)">
        <!-- 左侧状态装饰条 -->
        <view :class="['status-bar', item.status]"></view>
        
        <view class="card-content">
          <view class="card-header">
            <view class="order-info">
              <text class="room-name">{{ item.room?.name }}</text>
              <text class="order-no">{{ item.orderNo }}</text>
            </view>
            <view :class="['status-tag', item.status]">
              <view class="status-dot"></view>
              <text>{{ statusMap[item.status] }}</text>
            </view>
          </view>
          
          <view class="card-body">
            <view class="info-grid">
              <view class="info-item">
                <text class="info-label">开始时间</text>
                <text class="info-value">{{ formatDateTime(item.startTime) }}</text>
              </view>
              <view class="info-item" v-if="item.endTime">
                <text class="info-label">结束时间</text>
                <text class="info-value">{{ formatDateTime(item.endTime) }}</text>
              </view>
              <view class="info-item" v-if="item.duration || item.status === 'in_progress'">
                <text class="info-label">使用时长</text>
                <text class="info-value highlight">{{ formatDuration(displayDurationMinutes(item)) }}</text>
              </view>
            </view>

            <!-- 消费明细区块：进行中展示预估，结台后展示实际 -->
            <view class="consumption-details" v-if="showConsumptionCard(item)">
              <view class="detail-title">{{ item.status === 'in_progress' ? '消费明细（预估）' : '消费明细' }}</view>
              <view class="detail-list">
                <!-- 进行中：预估包间费 -->
                <view class="detail-item" v-if="item.status === 'in_progress'">
                  <text class="detail-name">包间费（约{{ estimateBillableHours(item) }}小时，{{ discountLabel(item) }}）</text>
                  <text class="detail-price">¥{{ formatMoney(estimateRoomFeeAfterDiscount(item)) }}</text>
                </view>
                <!-- 已结台/待支付：实际包间费 -->
                <view class="detail-item" v-else-if="item.amount > 0">
                  <text class="detail-name">包间费 ({{ discountLabel(item) }})</text>
                  <text class="detail-price">¥{{ formatMoney(roomFeePayable(item)) }}</text>
                </view>
                <!-- 附加商品 -->
                <view class="detail-item" v-for="goods in item.items" :key="goods.id">
                  <text class="detail-name">{{ goods.productName }} x{{ goods.quantity }}</text>
                  <text class="detail-price">¥{{ formatMoney(goods.amount) }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="card-footer">
            <view class="price-info">
              <text class="price-label">{{ priceLabel(item) }}</text>
              <view class="price-value">
                <text class="price-unit">¥</text>
                <text class="price-number">{{ formatMoney(estimateTotalAmount(item)) }}</text>
              </view>
            </view>
            <view class="actions">
              <button 
                v-if="item.status === 'in_progress'" 
                class="btn-warning-action" 
                @click.stop="handleEnd(item)"
              >
                <text>结台结算</text>
              </button>
              <button 
                v-if="item.status === 'pending_payment'" 
                class="btn-primary-action" 
                @click.stop="goToPay(item)"
              >
                <text>去支付</text>
              </button>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="empty-state" v-else>
      <view class="empty-icon">
        <text>📋</text>
      </view>
      <text class="empty-text">暂无订单记录</text>
      <text class="empty-desc">去首页预约包间吧</text>
      <button class="empty-btn" @click="goToIndex">
        <text>去预约</text>
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, onUnmounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyOrders, endOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'
import { onWsMessage, offWsMessage } from '@/utils/websocket'

const userStore = useUserStore()

/** 每分钟刷新预估费用、使用时长（依赖此值触发视图更新） */
const tick = ref(0)
let estimateTimer = null

const statusMap = {
  pending: '待开始',
  in_progress: '进行中',
  pending_payment: '待支付',
  completed: '已完成',
  cancelled: '已取消'
}

const orders = ref([])

function handleWsOrderUpdate() {
  if (userStore.isLoggedIn) fetchOrders()
}

// tab 页会缓存，onMounted 只触发一次；用 onShow 保证从详情/支付页返回时列表刷新
onShow(() => {
  if (userStore.isLoggedIn) fetchOrders()
  onWsMessage('ORDER_UPDATE', handleWsOrderUpdate)
  if (estimateTimer) clearInterval(estimateTimer)
  estimateTimer = setInterval(() => {
    tick.value++
  }, 60000)
})

onUnmounted(() => {
  offWsMessage('ORDER_UPDATE', handleWsOrderUpdate)
  if (estimateTimer) {
    clearInterval(estimateTimer)
    estimateTimer = null
  }
})

async function fetchOrders() {
  try {
    const res = await getMyOrders()
    orders.value = res.data || []
  } catch (error) {
    console.error(error)
  }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatDuration(minutes) {
  if (minutes == null || minutes === '') return '-'
  const m = Number(minutes)
  if (!m || m < 0) return '-'
  const hours = Math.floor(m / 60)
  const mins = Math.floor(m % 60)
  return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`
}

function num(v) {
  const n = Number(v)
  return Number.isFinite(n) ? n : 0
}

function discountLabel(item) {
  const d = num(item.discount ?? 1)
  return d < 1 ? `${(d * 10).toFixed(1)}折` : '无折扣'
}

function formatMoney(v) {
  return num(v).toFixed(2)
}

/** 与后端 OrderServiceImpl 一致：不足 1 分钟按 1 分钟，计费小时数至少 1 */
function estimateBillableHours(item) {
  void tick.value
  if (!item.startTime || item.status !== 'in_progress') return 0
  const start = new Date(item.startTime).getTime()
  const minutes = Math.max(1, Math.floor((Date.now() - start) / 60000))
  return Math.max(1, Math.ceil(minutes / 60))
}

function estimateRoomFeeAfterDiscount(item) {
  void tick.value
  if (item.status !== 'in_progress') return 0
  const rate = num(item.room?.hourlyRate)
  const hours = estimateBillableHours(item)
  const roomPre = rate * hours
  return num(roomPre * num(item.discount ?? 1))
}

function sumGoodsAmount(item) {
  if (!item.items?.length) return 0
  return item.items.reduce((s, g) => s + num(g.amount), 0)
}

function roomFeePayable(item) {
  return num(item.amount) * num(item.discount ?? 1)
}

function estimateTotalAmount(item) {
  void tick.value
  if (item.status === 'in_progress') {
    return estimateRoomFeeAfterDiscount(item) + sumGoodsAmount(item)
  }
  return num(item.finalAmount)
}

function priceLabel(item) {
  if (item.status === 'in_progress') return '预估金额'
  if (item.paymentStatus === 'paid') return '已付金额'
  return '应付金额'
}

function showConsumptionCard(item) {
  if (item.status === 'in_progress' || item.status === 'pending_payment' || item.status === 'completed') {
    return true
  }
  return num(item.amount) > 0 || (item.items && item.items.length > 0)
}

function displayDurationMinutes(item) {
  void tick.value
  if (item.status === 'in_progress' && item.startTime) {
    const start = new Date(item.startTime).getTime()
    return Math.max(1, Math.floor((Date.now() - start) / 60000))
  }
  return item.duration
}

function goToDetail(item) {
  uni.navigateTo({ url: `/pages/order/detail?id=${item.id}` })
}

async function handleEnd(item) {
  uni.showModal({
    title: '提示',
    content: '确定要结束使用吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '结算中...' })
          const result = await endOrder(item.id)
          uni.hideLoading()
          uni.showToast({ title: `费用：¥${result.data.finalAmount}`, icon: 'none' })
          fetchOrders()
        } catch (error) {
          uni.hideLoading()
          console.error(error)
        }
      }
    }
  })
}

function goToPay(item) {
  uni.navigateTo({ url: `/pages/order/pay?id=${item.id}` })
}

function goToIndex() {
  uni.switchTab({ url: '/pages/index/index' })
}
</script>

<style lang="scss" scoped>
.order-list {
  min-height: 100vh;
  background: $uni-bg-color-page;
  padding: 24rpx;
}

.list-container {
  // 列表容器
}

.order-card {
  background: $uni-bg-color;
  border-radius: $uni-border-radius-lg;
  margin-bottom: 24rpx;
  display: flex;
  overflow: hidden;
  box-shadow: 
    0 2rpx 8rpx rgba(0, 0, 0, 0.04),
    0 8rpx 24rpx rgba(0, 0, 0, 0.06);
  transition: transform 0.2s ease;
  
  &:active {
    transform: scale(0.995);
  }
  
  .status-bar {
    width: 8rpx;
    flex-shrink: 0;
    
    &.pending {
      background: linear-gradient(180deg, #9CA3AF 0%, #D1D5DB 100%);
    }
    
    &.in_progress {
      background: linear-gradient(180deg, $uni-color-warning 0%, #FFB74D 100%);
    }
    
    &.pending_payment {
      background: linear-gradient(180deg, $uni-color-error 0%, #FF8A80 100%);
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
    align-items: flex-start;
    margin-bottom: 24rpx;

    .order-info {
      .room-name {
        font-size: 34rpx;
        font-weight: 600;
        color: $uni-text-color;
        display: block;
        margin-bottom: 8rpx;
      }
      
      .order-no {
        font-size: 24rpx;
        color: $uni-text-color-grey;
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
        background: $uni-bg-color-grey;
        color: $uni-text-color-grey;
        
        .status-dot {
          background: $uni-text-color-grey;
        }
      }
      
      &.in_progress {
        background: rgba(255, 152, 0, 0.12);
        color: $uni-color-warning;
        
        .status-dot {
          background: $uni-color-warning;
          box-shadow: 0 0 8rpx rgba(255, 152, 0, 0.5);
          animation: pulse 2s infinite;
        }
      }
      
      &.pending_payment {
        background: rgba(255, 107, 107, 0.12);
        color: $uni-color-error;
        
        .status-dot {
          background: $uni-color-error;
          box-shadow: 0 0 8rpx rgba(255, 107, 107, 0.5);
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
    .info-grid {
      display: flex;
      flex-wrap: wrap;
      gap: 20rpx;
      background: $uni-bg-color-grey;
      border-radius: $uni-border-radius-base;
      padding: 20rpx 24rpx;
      
      .info-item {
        min-width: 45%;
        
        .info-label {
          font-size: 22rpx;
          color: $uni-text-color-grey;
          display: block;
          margin-bottom: 6rpx;
        }
        
        .info-value {
          font-size: 28rpx;
          color: $uni-text-color;
          font-weight: 500;
          
          &.highlight {
            color: $uni-color-primary;
          }
        }
      }
    }

    .consumption-details {
      margin-top: 16rpx;
      padding: 16rpx 20rpx;
      background: #fafafa;
      border-radius: $uni-border-radius-base;
      
      .detail-title {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        margin-bottom: 12rpx;
        font-weight: 500;
      }
      
      .detail-list {
        display: flex;
        flex-direction: column;
        gap: 8rpx;
        
        .detail-item {
          display: flex;
          justify-content: space-between;
          font-size: 26rpx;
          color: $uni-text-color;
          
          .detail-name {
            color: $uni-text-color;
          }
          
          .detail-price {
            font-weight: 500;
          }
        }
      }
    }
  }

  .card-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-top: 24rpx;
    border-top: 1rpx solid $uni-border-color-light;
    margin-top: 24rpx;

    .price-info {
      .price-label {
        font-size: 24rpx;
        color: $uni-text-color-grey;
        display: block;
        margin-bottom: 6rpx;
      }
      
      .price-value {
        display: flex;
        align-items: baseline;
        color: $uni-color-error;
        font-weight: 700;
        
        .price-unit {
          font-size: 26rpx;
        }
        
        .price-number {
          font-size: 44rpx;
        }
      }
    }

    .actions {
      display: flex;
      gap: 16rpx;

      .btn-warning-action {
        background: linear-gradient(135deg, $uni-color-warning 0%, #FFB74D 100%);
        color: #fff;
        border: none;
        border-radius: 12rpx;
        font-size: 26rpx;
        font-weight: 600;
        padding: 16rpx 32rpx;
        box-shadow: 0 6rpx 16rpx rgba(255, 152, 0, 0.3);
        
        &:active {
          transform: scale(0.98);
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
}

// 脉冲动画（进行中状态）
@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(255, 152, 0, 0.4);
  }
  70% {
    box-shadow: 0 0 0 8rpx rgba(255, 152, 0, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(255, 152, 0, 0);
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
