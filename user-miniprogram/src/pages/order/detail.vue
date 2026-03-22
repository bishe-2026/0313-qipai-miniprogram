<template>
  <view class="order-detail" v-if="order">
    <view class="status-header" :class="order.status">
      <text class="status-text">{{ statusMap[order.status] }}</text>
      <text class="status-desc" v-if="order.status === 'in_progress'">
        已使用 {{ formatDuration(currentDuration) }}
      </text>
    </view>

    <view class="info-card card">
      <view class="card-title">订单信息</view>
      <view class="info-row">
        <text class="label">订单号</text>
        <text class="value">{{ order.orderNo }}</text>
      </view>
      <view class="info-row">
        <text class="label">包间</text>
        <text class="value">{{ order.room?.name }}</text>
      </view>
      <view class="info-row">
        <text class="label">开始时间</text>
        <text class="value">{{ formatDateTime(order.startTime) }}</text>
      </view>
      <view class="info-row" v-if="order.endTime">
        <text class="label">结束时间</text>
        <text class="value">{{ formatDateTime(order.endTime) }}</text>
      </view>
      <view class="info-row">
        <text class="label">使用时长</text>
        <text class="value">{{ formatDuration(order.duration || currentDuration) }}</text>
      </view>
    </view>

    <view class="price-card card">
      <view class="card-title">费用明细</view>
      <view class="info-row">
        <text class="label">包间单价</text>
        <text class="value">¥{{ order.room?.hourlyRate }}/小时</text>
      </view>
      <view class="info-row">
        <text class="label">包间费用</text>
        <text class="value">¥{{ formatAmount(order.amount || currentAmount) }}</text>
      </view>
      <view class="info-row">
        <text class="label">商品费用</text>
        <text class="value">¥{{ formatAmount(order.goodsAmount) }}</text>
      </view>
      <view class="info-row">
        <text class="label">会员折扣</text>
        <text class="value">{{ ((order.discount || 1) * 100).toFixed(0) }}%</text>
      </view>
      <view class="info-row total">
        <text class="label">应付金额</text>
        <text class="value price">¥{{ formatAmount(order.finalAmount || currentFinalAmount) }}</text>
      </view>
    </view>

    <view class="goods-card card">
      <view class="card-title card-title-flex">
        <text>商品清单</text>
        <button
          v-if="['in_progress', 'pending_payment'].includes(order.status)"
          class="btn-text-small"
          @click="goToProducts"
        >
          点商品
        </button>
      </view>
      <view v-if="order.items && order.items.length > 0">
        <view class="goods-item" v-for="item in order.items" :key="item.id">
          <view class="goods-main">
            <text class="goods-name">{{ item.productName }}</text>
            <text class="goods-meta">¥{{ formatAmount(item.unitPrice) }} × {{ item.quantity }}</text>
          </view>
          <view class="goods-side">
            <text class="goods-amount">¥{{ formatAmount(item.amount) }}</text>
            <button
              v-if="['in_progress', 'pending_payment'].includes(order.status)"
              class="btn-delete"
              @click="handleDeleteItem(item)"
            >
              删除
            </button>
          </view>
        </view>
      </view>
      <view class="empty-goods" v-else>
        <text>暂未添加商品</text>
      </view>
    </view>

    <view class="action-bar" v-if="order.status === 'in_progress'">
      <button class="btn-secondary-action" @click="goToProducts">点商品</button>
      <button class="btn-warning-action" @click="handleEnd">结束使用</button>
    </view>

    <view class="action-bar" v-if="order.status === 'pending_payment'">
      <button class="btn-secondary-action" @click="goToProducts">继续点商品</button>
      <button class="btn-primary-action" @click="goToPay">立即支付</button>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getOrderById, calculateOrderAmount, endOrder, deleteOrderItem } from '@/api/order'
import { onWsMessage, offWsMessage } from '@/utils/websocket'

const statusMap = {
  pending: '待开始',
  in_progress: '进行中',
  pending_payment: '待支付',
  completed: '已完成',
  cancelled: '已取消'
}

const order = ref(null)
const orderId = ref('')
let refreshTimer = null

const currentDuration = computed(() => {
  if (!order.value || !order.value.startTime) return 0
  if (order.value.duration) return order.value.duration

  const start = new Date(order.value.startTime)
  const now = new Date()
  return Math.floor((now - start) / 60000)
})

const currentAmount = computed(() => {
  if (!order.value || !order.value.room) return 0
  const hours = Math.ceil(currentDuration.value / 60)
  return (order.value.room.hourlyRate * hours).toFixed(2)
})

const currentFinalAmount = computed(() => {
  if (!order.value) return 0
  const goodsAmount = Number(order.value.goodsAmount || 0)
  return (Number(currentAmount.value) * (order.value.discount || 1) + goodsAmount).toFixed(2)
})

function handleWsOrderUpdate() {
  fetchOrderDetail()
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  orderId.value = currentPage.options.id
  fetchOrderDetail()

  onWsMessage('ORDER_UPDATE', handleWsOrderUpdate)
  refreshTimer = setInterval(() => {
    if (order.value?.status === 'in_progress') {
      fetchOrderDetail()
    }
  }, 60000)
})

onUnmounted(() => {
  offWsMessage('ORDER_UPDATE', handleWsOrderUpdate)
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})

async function fetchOrderDetail() {
  try {
    const res = order.value?.status === 'in_progress'
      ? await calculateOrderAmount(orderId.value)
      : await getOrderById(orderId.value)
    order.value = res.data
  } catch (error) {
    console.error(error)
  }
}

function formatDateTime(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

function formatDuration(minutes) {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}

async function handleEnd() {
  uni.showModal({
    title: '提示',
    content: '确定要结束使用吗？',
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '结算中...' })
          const result = await endOrder(orderId.value)
          order.value = result.data
          uni.hideLoading()
          uni.showToast({ title: '结算成功', icon: 'success' })
        } catch (error) {
          uni.hideLoading()
          console.error(error)
        }
      }
    }
  })
}

function goToPay() {
  uni.navigateTo({ url: `/pages/order/pay?id=${orderId.value}` })
}

function goToProducts() {
  uni.navigateTo({ url: `/pages/order/products?id=${orderId.value}` })
}

function handleDeleteItem(item) {
  uni.showModal({
    title: '提示',
    content: `确定删除商品“${item.productName}”吗？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '处理中...' })
          const result = await deleteOrderItem(orderId.value, item.id)
          order.value = result.data
          uni.hideLoading()
          uni.showToast({ title: '已删除', icon: 'success' })
        } catch (error) {
          uni.hideLoading()
          console.error(error)
        }
      }
    }
  })
}
</script>

<style lang="scss" scoped>
.order-detail {
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 180rpx;
}

.status-header {
  padding: 60rpx 30rpx;
  text-align: center;
  color: #fff;

  &.in_progress { background: linear-gradient(135deg, #e6a23c, #f0c78a); }
  &.pending_payment { background: linear-gradient(135deg, #f56c6c, #f89898); }
  &.completed { background: linear-gradient(135deg, #67c23a, #95d475); }
  &.cancelled { background: linear-gradient(135deg, #909399, #c0c4cc); }
  &.pending { background: linear-gradient(135deg, #909399, #c0c4cc); }

  .status-text {
    font-size: 40rpx;
    font-weight: bold;
    display: block;
    margin-bottom: 12rpx;
  }

  .status-desc {
    font-size: 28rpx;
    opacity: 0.9;
  }
}

.info-card,
.price-card,
.goods-card {
  margin: 20rpx;

  .card-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 24rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #f5f5f5;
  }

  .card-title-flex {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}

.info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20rpx;

  .label {
    font-size: 28rpx;
    color: #999;
  }

  .value {
    font-size: 28rpx;
    color: #333;

    &.price {
      font-size: 40rpx;
      color: #f56c6c;
      font-weight: bold;
    }
  }

  &.total {
    padding-top: 20rpx;
    border-top: 1rpx solid #f5f5f5;
    margin-top: 10rpx;
  }
}

.goods-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f5f5f5;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.goods-main {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
}

.goods-name {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.goods-meta {
  font-size: 24rpx;
  color: #999;
}

.goods-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10rpx;
}

.goods-amount {
  font-size: 30rpx;
  color: #f56c6c;
  font-weight: 600;
}

.empty-goods {
  text-align: center;
  color: #999;
  font-size: 26rpx;
  padding: 30rpx 0 10rpx;
}

.btn-text-small {
  background: rgba(91, 107, 224, 0.12);
  color: #5b6be0;
  border: none;
  border-radius: 24rpx;
  font-size: 24rpx;
  padding: 10rpx 24rpx;

  &::after {
    border: none;
  }
}

.btn-delete {
  background: transparent;
  color: #f56c6c;
  border: none;
  font-size: 24rpx;
  padding: 0;

  &::after {
    border: none;
  }
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  padding-bottom: calc(20rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
  display: flex;
  gap: 20rpx;

  button {
    flex: 1;
    height: 88rpx;
    line-height: 88rpx;
    font-size: 30rpx;
    border-radius: 44rpx;
  }
}

.btn-secondary-action {
  background: #eef2ff;
  color: #5b6be0;
  border: none;

  &::after {
    border: none;
  }
}

.btn-warning-action {
  background: linear-gradient(135deg, #e6a23c, #f0c78a);
  color: #fff;
  border: none;

  &::after {
    border: none;
  }
}

.btn-primary-action {
  background: linear-gradient(135deg, #5b6be0 0%, #7c8cff 100%);
  color: #fff;
  border: none;

  &::after {
    border: none;
  }
}
</style>
