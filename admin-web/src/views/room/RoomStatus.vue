<template>
  <div class="room-status-page">
    <div class="page-header">
      <h2>包间实时状态</h2>
      <el-button @click="fetchRoomStatus">
        <el-icon><Refresh /></el-icon>
        刷新
      </el-button>
    </div>

    <div class="room-grid" v-loading="loading">
      <div
        v-for="room in roomList"
        :key="room.id"
        :class="['room-card', room.status]"
        @click="handleRoomClick(room)"
      >
        <div class="room-header">
          <span class="room-name">{{ room.name }}</span>
          <el-tag :class="['status-tag', room.status]" size="small">
            {{ statusMap[room.status] }}
          </el-tag>
        </div>
        <div class="room-info">
          <p><el-icon><House /></el-icon> {{ typeMap[room.type] }}</p>
          <p><el-icon><User /></el-icon> {{ room.capacity }}人</p>
          <p><el-icon><Money /></el-icon> ¥{{ room.hourlyRate }}/小时</p>
        </div>
        <div class="room-action" v-if="room.status === 'available'">
          <el-button type="primary" size="small" @click.stop="handleStartOrder(room)">
            开台
          </el-button>
        </div>
        <div class="room-action" v-else-if="room.status === 'in_use'">
          <el-button type="warning" size="small" @click.stop="handleViewOrder(room)">
            查看订单
          </el-button>
        </div>
      </div>
    </div>

    <el-dialog v-model="orderDialogVisible" title="开台" width="400px">
      <el-form :model="orderForm" label-width="80px">
        <el-form-item label="包间">
          <el-input :value="selectedRoom?.name" disabled />
        </el-form-item>
        <el-form-item label="价格">
          <el-input :value="`¥${selectedRoom?.hourlyRate}/小时`" disabled />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="orderForm.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="orderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleConfirmStart">确认开台</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="orderDetailVisible" title="订单详情" width="860px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="包间">{{ currentOrder.room?.name }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentOrder.user?.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ currentOrder.startTime }}</el-descriptions-item>
          <el-descriptions-item label="已用时长">{{ formatDuration(currentOrder.duration) }}</el-descriptions-item>
          <el-descriptions-item label="包间费用">¥{{ formatAmount(currentOrder.amount) }}</el-descriptions-item>
          <el-descriptions-item label="商品费用">¥{{ formatAmount(currentOrder.goodsAmount) }}</el-descriptions-item>
          <el-descriptions-item label="当前应收">
            <span class="price-text">¥{{ formatAmount(currentOrder.finalAmount) }}</span>
          </el-descriptions-item>
        </el-descriptions>

        <div class="goods-section">
          <div class="section-title">
            <span>商品清单</span>
            <el-button
              type="primary"
              size="small"
              @click="openAddItemDialog"
              :disabled="!['in_progress', 'pending_payment'].includes(currentOrder.status)"
            >
              点商品
            </el-button>
          </div>
          <el-table :data="currentOrder.items || []" size="small" border empty-text="暂未添加商品">
            <el-table-column prop="productName" label="商品名称" min-width="140" />
            <el-table-column label="单价" width="110">
              <template #default="{ row }">
                ¥{{ formatAmount(row.unitPrice) }}
              </template>
            </el-table-column>
            <el-table-column prop="quantity" label="数量" width="90" />
            <el-table-column label="小计" width="110">
              <template #default="{ row }">
                ¥{{ formatAmount(row.amount) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="90">
              <template #default="{ row }">
                <el-button
                  type="danger"
                  link
                  @click="handleDeleteItem(row)"
                  :disabled="!['in_progress', 'pending_payment'].includes(currentOrder.status)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </template>
      <template #footer>
        <el-button @click="orderDetailVisible = false">关闭</el-button>
        <el-button type="primary" @click="handleRefreshOrder">刷新费用</el-button>
        <el-button type="warning" @click="handleEndOrder" :disabled="currentOrder?.status !== 'in_progress'">结台</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="addItemVisible" title="添加商品" width="420px">
      <el-form :model="addItemForm" label-width="80px">
        <el-form-item label="商品">
          <el-select
            v-model="addItemForm.productId"
            filterable
            placeholder="请选择商品"
            style="width: 100%"
            :loading="productsLoading"
          >
            <el-option
              v-for="product in productOptions"
              :key="product.id"
              :label="`${product.name} | ¥${formatAmount(product.price)} | 库存${product.stock}`"
              :value="product.id"
              :disabled="product.stock <= 0"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="数量">
          <el-input-number v-model="addItemForm.quantity" :min="1" :precision="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addItemVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitAddItem">确认添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getRoomStatus } from '@/api/room'
import {
  createOrder,
  getActiveOrderByRoom,
  calculateOrderAmount,
  endOrder,
  addOrderItem,
  deleteOrderItem
} from '@/api/order'
import { getPublicProducts } from '@/api/product'
import { onMessage, offMessage } from '@/utils/websocket'

const typeMap = { mahjong: '麻将房', poker: '棋牌房', vip: 'VIP包间' }
const statusMap = { available: '空闲', in_use: '使用中', maintenance: '维护中' }

const loading = ref(false)
const submitLoading = ref(false)
const productsLoading = ref(false)
const orderDialogVisible = ref(false)
const orderDetailVisible = ref(false)
const addItemVisible = ref(false)
const roomList = ref([])
const productOptions = ref([])
const selectedRoom = ref(null)
const currentOrder = ref(null)
let refreshTimer = null

const orderForm = reactive({
  remark: ''
})

const addItemForm = reactive({
  productId: '',
  quantity: 1
})

function handleWsNotify() {
  fetchRoomStatus()
}

onMounted(() => {
  fetchRoomStatus()
  onMessage('ROOM_STATUS_CHANGE', handleWsNotify)
  onMessage('ORDER_UPDATE', handleWsNotify)
  refreshTimer = setInterval(fetchRoomStatus, 60000)
})

onUnmounted(() => {
  offMessage('ROOM_STATUS_CHANGE', handleWsNotify)
  offMessage('ORDER_UPDATE', handleWsNotify)
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})

async function fetchRoomStatus() {
  loading.value = true
  try {
    const res = await getRoomStatus()
    roomList.value = res.data
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

async function fetchProductOptions() {
  productsLoading.value = true
  try {
    const res = await getPublicProducts()
    productOptions.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    productsLoading.value = false
  }
}

function handleRoomClick(room) {
  if (room.status === 'in_use') {
    handleViewOrder(room)
  }
}

function handleStartOrder(room) {
  selectedRoom.value = room
  orderForm.remark = ''
  orderDialogVisible.value = true
}

async function handleConfirmStart() {
  submitLoading.value = true
  try {
    await createOrder({
      roomId: selectedRoom.value.id,
      remark: orderForm.remark
    })
    ElMessage.success('开台成功')
    orderDialogVisible.value = false
    fetchRoomStatus()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

async function handleViewOrder(room) {
  try {
    const res = await getActiveOrderByRoom(room.id)
    if (res.data) {
      const calcRes = await calculateOrderAmount(res.data.id)
      currentOrder.value = calcRes.data
      orderDetailVisible.value = true
    } else {
      ElMessage.info('暂无进行中的订单')
    }
  } catch (error) {
    console.error(error)
  }
}

async function handleRefreshOrder() {
  if (!currentOrder.value) return
  try {
    const res = await calculateOrderAmount(currentOrder.value.id)
    currentOrder.value = res.data
    ElMessage.success('已刷新')
  } catch (error) {
    console.error(error)
  }
}

async function handleEndOrder() {
  await ElMessageBox.confirm('确定要结台吗？', '提示', { type: 'warning' })
  try {
    const res = await endOrder(currentOrder.value.id)
    currentOrder.value = res.data
    ElMessage.success(`结台成功，费用：¥${res.data.finalAmount}`)
    orderDetailVisible.value = false
    fetchRoomStatus()
  } catch (error) {
    console.error(error)
  }
}

async function openAddItemDialog() {
  addItemForm.productId = ''
  addItemForm.quantity = 1
  addItemVisible.value = true
  await fetchProductOptions()
}

async function handleSubmitAddItem() {
  if (!addItemForm.productId) {
    ElMessage.warning('请选择商品')
    return
  }
  submitLoading.value = true
  try {
    const res = await addOrderItem(currentOrder.value.id, {
      productId: addItemForm.productId,
      quantity: addItemForm.quantity
    })
    currentOrder.value = res.data
    addItemVisible.value = false
    ElMessage.success('商品添加成功')
    fetchRoomStatus()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

async function handleDeleteItem(item) {
  await ElMessageBox.confirm(`确定删除商品“${item.productName}”吗？`, '提示', { type: 'warning' })
  try {
    const res = await deleteOrderItem(currentOrder.value.id, item.id)
    currentOrder.value = res.data
    ElMessage.success('商品删除成功')
  } catch (error) {
    console.error(error)
  }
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
</script>

<style lang="scss" scoped>
.room-status-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;

    h2 {
      font-size: 20px;
      color: #333;
    }
  }

  .room-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
    gap: 20px;
  }

  .room-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    cursor: pointer;
    transition: all 0.3s;
    border: 2px solid transparent;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
    }

    &.available {
      border-color: #67c23a;

      .room-header {
        background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
      }
    }

    &.in_use {
      border-color: #e6a23c;

      .room-header {
        background: linear-gradient(135deg, #e6a23c 0%, #f0c78a 100%);
      }
    }

    &.maintenance {
      border-color: #909399;

      .room-header {
        background: linear-gradient(135deg, #909399 0%, #c0c4cc 100%);
      }
    }

    .room-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 12px 16px;
      margin: -20px -20px 16px -20px;
      border-radius: 10px 10px 0 0;
      color: #fff;

      .room-name {
        font-size: 18px;
        font-weight: bold;
      }

      .status-tag {
        background: rgba(255, 255, 255, 0.2);
        border: none;
        color: #fff;
      }
    }

    .room-info {
      p {
        display: flex;
        align-items: center;
        gap: 8px;
        margin-bottom: 8px;
        color: #666;
        font-size: 14px;
      }
    }

    .room-action {
      margin-top: 16px;
      text-align: center;
    }
  }
}

.goods-section {
  margin-top: 20px;

  .section-title {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12px;
    font-weight: 600;
    color: #333;
  }
}

.price-text {
  color: #f56c6c;
  font-weight: bold;
}
</style>
