<template>
  <view class="pay-page" v-if="order">
    <view class="amount-card card">
      <text class="label">应付金额</text>
      <text class="amount">¥{{ order.finalAmount }}</text>
    </view>

    <view class="order-info card">
      <view class="info-row">
        <text class="label">订单号</text>
        <text class="value">{{ order.orderNo }}</text>
      </view>
      <view class="info-row">
        <text class="label">包间</text>
        <text class="value">{{ order.room?.name }}</text>
      </view>
      <view class="info-row">
        <text class="label">使用时长</text>
        <text class="value">{{ formatDuration(order.duration) }}</text>
      </view>
    </view>

    <view class="payment-methods card">
      <view class="card-title">选择支付方式</view>
      <view 
        v-for="method in paymentMethods" 
        :key="method.value"
        :class="['method-item', selectedMethod === method.value ? 'active' : '']"
        @click="selectedMethod = method.value"
      >
        <view class="method-left">
          <text class="method-icon">{{ method.icon }}</text>
          <text class="method-name">{{ method.label }}</text>
        </view>
        <view class="method-check" v-if="selectedMethod === method.value">✓</view>
      </view>
    </view>

    <view class="action-bar">
      <button class="btn-primary" @click="handlePay">确认支付</button>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getOrderById, payOrder } from '@/api/order'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const order = ref(null)
const orderId = ref('')
const selectedMethod = ref('wechat')

const paymentMethods = [
  { value: 'wechat', label: '微信支付', icon: '💳' },
  { value: 'alipay', label: '支付宝', icon: '💰' },
  { value: 'balance', label: `余额支付`, icon: '🏦' },
  { value: 'cash', label: '现金支付', icon: '💵' }
]

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  orderId.value = currentPage.options.id
  fetchOrderDetail()
})

async function fetchOrderDetail() {
  try {
    const res = await getOrderById(orderId.value)
    order.value = res.data
  } catch (error) {
    console.error(error)
  }
}

function formatDuration(minutes) {
  if (!minutes) return '-'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`
}

async function handlePay() {
  // 模拟支付流程
  uni.showModal({
    title: '模拟支付',
    content: `确认使用${getMethodLabel(selectedMethod.value)}支付 ¥${order.value.finalAmount}？`,
    success: async (res) => {
      if (res.confirm) {
        try {
          uni.showLoading({ title: '支付中...' })
          
          await payOrder(orderId.value, {
            paymentMethod: selectedMethod.value
          })
          
          uni.hideLoading()
          
          // 更新用户信息（余额支付后）
          if (selectedMethod.value === 'balance') {
            userStore.fetchUserInfo()
          }
          
          uni.showToast({ title: '支付成功', icon: 'success' })
          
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

function getMethodLabel(value) {
  const method = paymentMethods.find(m => m.value === value)
  return method ? method.label : value
}
</script>

<style lang="scss" scoped>
.pay-page {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
  padding-bottom: 150rpx;
}

.amount-card {
  text-align: center;
  padding: 60rpx 30rpx;

  .label {
    font-size: 28rpx;
    color: #999;
    display: block;
    margin-bottom: 16rpx;
  }

  .amount {
    font-size: 72rpx;
    color: #f56c6c;
    font-weight: bold;
  }
}

.order-info {
  .info-row {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20rpx;

    &:last-child {
      margin-bottom: 0;
    }

    .label {
      font-size: 28rpx;
      color: #999;
    }

    .value {
      font-size: 28rpx;
      color: #333;
    }
  }
}

.payment-methods {
  .card-title {
    font-size: 30rpx;
    font-weight: bold;
    color: #333;
    margin-bottom: 24rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #f5f5f5;
  }

  .method-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 30rpx 0;
    border-bottom: 1rpx solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    &.active {
      .method-name {
        color: #667eea;
      }
    }

    .method-left {
      display: flex;
      align-items: center;

      .method-icon {
        font-size: 40rpx;
        margin-right: 20rpx;
      }

      .method-name {
        font-size: 30rpx;
        color: #333;
      }
    }

    .method-check {
      width: 40rpx;
      height: 40rpx;
      background: #667eea;
      color: #fff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24rpx;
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
