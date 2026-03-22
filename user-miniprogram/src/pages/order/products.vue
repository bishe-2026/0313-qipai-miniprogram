<template>
  <view class="order-products" v-if="order">
    <view class="summary-card card">
      <view class="summary-top">
        <view>
          <text class="summary-label">当前订单</text>
          <text class="summary-order">{{ order.orderNo }}</text>
        </view>
        <text class="summary-room">{{ order.room?.name }}</text>
      </view>
      <view class="summary-grid">
        <view class="summary-item">
          <text class="item-label">包间费</text>
          <text class="item-value">¥{{ formatAmount(order.amount) }}</text>
        </view>
        <view class="summary-item">
          <text class="item-label">商品费</text>
          <text class="item-value">¥{{ formatAmount(order.goodsAmount) }}</text>
        </view>
        <view class="summary-item total">
          <text class="item-label">当前应付</text>
          <text class="item-value price">¥{{ formatAmount(order.finalAmount) }}</text>
        </view>
      </view>
    </view>

    <view class="search-card card">
      <input
        v-model="keyword"
        class="search-input"
        placeholder="搜索商品名称或分类"
        confirm-type="search"
      />
    </view>

    <view class="goods-card card">
      <view class="card-title">可选商品</view>
      <view v-if="filteredProducts.length > 0">
        <view class="product-item" v-for="product in filteredProducts" :key="product.id">
          <view class="product-main">
            <view class="product-top">
              <text class="product-name">{{ product.name }}</text>
              <text class="product-category">{{ product.category || '未分类' }}</text>
            </view>
            <text class="product-desc" v-if="product.description">{{ product.description }}</text>
            <view class="product-meta">
              <text class="product-price">¥{{ formatAmount(product.price) }}</text>
              <text class="product-stock">库存 {{ product.stock }}</text>
              <text class="product-selected" v-if="selectedCountMap[product.id]">
                已点 {{ selectedCountMap[product.id] }}
              </text>
            </view>
          </view>
          <view class="product-actions">
            <input
              type="number"
              class="qty-input"
              v-model="quantities[product.id]"
              placeholder="数量"
            />
            <button
              class="product-add-btn"
              :class="{ disabled: product.stock <= 0 }"
              :disabled="product.stock <= 0"
              @click="handleAdd(product)"
            >
              <text class="product-add-btn-text">
                {{ product.stock > 0 ? '加入订单' : '已售罄' }}
              </text>
            </button>
          </view>
        </view>
      </view>
      <view class="empty-goods" v-else>
        <text>暂无可选商品</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getPublicProducts } from '@/api/product'
import { getOrderById, calculateOrderAmount, addOrderItem } from '@/api/order'

const order = ref(null)
const orderId = ref('')
const products = ref([])
const keyword = ref('')
const quantities = ref({})

const selectedCountMap = computed(() => {
  const map = {}
  ;(order.value?.items || []).forEach(item => {
    map[item.productId] = item.quantity
  })
  return map
})

const filteredProducts = computed(() => {
  const text = keyword.value.trim().toLowerCase()
  if (!text) return products.value
  return products.value.filter(item =>
    item.name?.toLowerCase().includes(text) || item.category?.toLowerCase().includes(text)
  )
})

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  orderId.value = currentPage.options.id
  fetchPageData()
})

onShow(() => {
  if (orderId.value) {
    fetchPageData()
  }
})

async function fetchPageData() {
  await Promise.all([fetchOrderDetail(), fetchProducts()])
}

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

async function fetchProducts() {
  try {
    const res = await getPublicProducts()
    products.value = res.data || []
    const nextQuantities = {}
    products.value.forEach(item => {
      nextQuantities[item.id] = quantities.value[item.id] || 1
    })
    quantities.value = nextQuantities
  } catch (error) {
    console.error(error)
  }
}

async function handleAdd(product) {
  if (!order.value || !['in_progress', 'pending_payment'].includes(order.value.status)) {
    uni.showToast({ title: '当前订单不可添加商品', icon: 'none' })
    return
  }
  const quantity = Number(quantities.value[product.id] || 1)
  if (!quantity || quantity < 1) {
    uni.showToast({ title: '请输入正确数量', icon: 'none' })
    return
  }
  try {
    uni.showLoading({ title: '添加中...' })
    const res = await addOrderItem(orderId.value, {
      productId: product.id,
      quantity
    })
    order.value = res.data
    quantities.value[product.id] = 1
    uni.hideLoading()
    uni.showToast({ title: '已加入订单', icon: 'success' })
    fetchProducts()
  } catch (error) {
    uni.hideLoading()
    console.error(error)
  }
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}
</script>

<style lang="scss" scoped>
.order-products {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
  padding-bottom: 40rpx;
}

.summary-card {
  .summary-top {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24rpx;
  }

  .summary-label {
    font-size: 24rpx;
    color: #999;
    display: block;
    margin-bottom: 8rpx;
  }

  .summary-order {
    font-size: 28rpx;
    color: #333;
    font-weight: 600;
  }

  .summary-room {
    font-size: 28rpx;
    color: #5b6be0;
    font-weight: 600;
  }

  .summary-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16rpx;
  }

  .summary-item {
    background: #f8f9ff;
    border-radius: 16rpx;
    padding: 20rpx;

    .item-label {
      display: block;
      font-size: 22rpx;
      color: #999;
      margin-bottom: 8rpx;
    }

    .item-value {
      font-size: 30rpx;
      color: #333;
      font-weight: 600;

      &.price {
        color: #f56c6c;
      }
    }
  }
}

.search-card {
  .search-input {
    width: 100%;
    height: 80rpx;
    background: #f5f5f5;
    border-radius: 14rpx;
    padding: 0 24rpx;
    font-size: 28rpx;
    box-sizing: border-box;
  }
}

.goods-card {
  .card-title {
    font-size: 30rpx;
    font-weight: 600;
    color: #333;
    margin-bottom: 20rpx;
  }
}

.product-item {
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;

  &:last-child {
    border-bottom: none;
    padding-bottom: 0;
  }
}

.product-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10rpx;
}

.product-name {
  font-size: 30rpx;
  color: #333;
  font-weight: 600;
}

.product-category {
  font-size: 22rpx;
  color: #5b6be0;
  background: rgba(91, 107, 224, 0.12);
  padding: 6rpx 16rpx;
  border-radius: 20rpx;
}

.product-desc {
  display: block;
  margin-bottom: 12rpx;
  font-size: 24rpx;
  color: #999;
}

.product-meta {
  display: flex;
  gap: 18rpx;
  flex-wrap: wrap;
  margin-bottom: 18rpx;
  font-size: 24rpx;
}

.product-price {
  color: #f56c6c;
  font-weight: 600;
}

.product-stock,
.product-selected {
  color: #666;
}

.product-actions {
  display: flex;
  gap: 16rpx;
  align-items: center;
}

.qty-input {
  width: 160rpx;
  height: 72rpx;
  background: #f5f5f5;
  border-radius: 12rpx;
  padding: 0 20rpx;
  font-size: 28rpx;
  box-sizing: border-box;
}

.product-add-btn {
  flex: 1;
  height: 72rpx;
  padding: 0;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 14rpx;
  background: linear-gradient(135deg, #5b6be0 0%, #8b5cf6 100%);
  box-shadow: 0 6rpx 16rpx rgba(91, 107, 224, 0.22);
  box-sizing: border-box;

  &::after {
    border: none;
  }

  &:active {
    transform: scale(0.99);
  }

  &.disabled {
    background: linear-gradient(135deg, #c7cdfa 0%, #d8c2fb 100%);
    box-shadow: none;
  }
}

.product-add-btn-text {
  font-size: 28rpx;
  line-height: 1;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.98);
  text-align: center;
}

.product-add-btn.disabled .product-add-btn-text {
  color: rgba(255, 255, 255, 0.8);
}

.empty-goods {
  text-align: center;
  padding: 60rpx 0 20rpx;
  font-size: 26rpx;
  color: #999;
}
</style>
