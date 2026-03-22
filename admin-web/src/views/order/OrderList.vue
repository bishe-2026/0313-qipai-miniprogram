<template>
  <div class="page-container">
    <div class="card-box">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-select v-model="searchRoomId" placeholder="选择包间" clearable style="width: 150px">
          <el-option v-for="room in roomList" :key="room.id" :label="room.name" :value="room.id" />
        </el-select>
        <el-select v-model="searchStatus" placeholder="订单状态" clearable style="width: 120px">
          <el-option label="进行中" value="in_progress" />
          <el-option label="待支付" value="pending_payment" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-select v-model="searchPaymentStatus" placeholder="支付状态" clearable style="width: 120px">
          <el-option label="未支付" value="unpaid" />
          <el-option label="已支付" value="paid" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 订单表格 -->
      <el-table :data="orderList" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column label="用户" width="120">
          <template #default="{ row }">
            {{ row.user?.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="包间" width="100">
          <template #default="{ row }">
            {{ row.room?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="时长" width="100">
          <template #default="{ row }">
            {{ formatDuration(row.duration) }}
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100">
          <template #default="{ row }">
            ¥{{ row.finalAmount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="支付" width="100">
          <template #default="{ row }">
            <el-tag :type="row.paymentStatus === 'paid' ? 'success' : 'warning'">
              {{ row.paymentStatus === 'paid' ? '已支付' : '未支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <template v-if="row.status === 'in_progress'">
              <el-button type="warning" link @click="handleEnd(row)">结台</el-button>
            </template>
            <template v-else-if="row.status === 'pending_payment'">
              <el-button type="success" link @click="handlePay(row)">收款</el-button>
            </template>
            <template v-if="['in_progress', 'pending_payment'].includes(row.status)">
              <el-button type="danger" link @click="handleCancel(row)">取消</el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="fetchOrderList"
        @current-change="fetchOrderList"
      />
    </div>

    <!-- 订单详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="760px">
      <template v-if="currentOrder">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="包间">{{ currentOrder.room?.name }}</el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentOrder.user?.nickname }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentOrder.user?.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ currentOrder.startTime }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ currentOrder.endTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="时长">{{ formatDuration(currentOrder.duration) }}</el-descriptions-item>
          <el-descriptions-item label="包间原价">¥{{ formatAmount(currentOrder.amount) }}</el-descriptions-item>
          <el-descriptions-item label="会员折扣">{{ ((currentOrder.discount || 1) * 100).toFixed(0) }}%</el-descriptions-item>
          <el-descriptions-item label="商品费用">¥{{ formatAmount(currentOrder.goodsAmount) }}</el-descriptions-item>
          <el-descriptions-item label="实付金额">
            <span style="color: #f56c6c; font-weight: bold;">¥{{ formatAmount(currentOrder.finalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="订单状态">{{ statusMap[currentOrder.status] }}</el-descriptions-item>
          <el-descriptions-item label="支付状态">
            {{ currentOrder.paymentStatus === 'paid' ? '已支付' : '未支付' }}
          </el-descriptions-item>
          <el-descriptions-item label="支付方式">{{ paymentMethodMap[currentOrder.paymentMethod] || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注">{{ currentOrder.remark || '-' }}</el-descriptions-item>
        </el-descriptions>

        <div class="goods-section">
          <div class="goods-title">商品清单</div>
          <el-table :data="currentOrder.items || []" size="small" border empty-text="暂无商品">
            <el-table-column prop="productName" label="商品名称" min-width="160" />
            <el-table-column prop="quantity" label="数量" width="100" />
            <el-table-column label="单价" width="120">
              <template #default="{ row }">
                ¥{{ formatAmount(row.unitPrice) }}
              </template>
            </el-table-column>
            <el-table-column label="小计" width="120">
              <template #default="{ row }">
                ¥{{ formatAmount(row.amount) }}
              </template>
            </el-table-column>
          </el-table>
        </div>
      </template>
    </el-dialog>

    <!-- 收款弹窗 -->
    <el-dialog v-model="payVisible" title="收款" width="400px">
      <el-form :model="payForm" label-width="100px">
        <el-form-item label="应收金额">
          <span style="font-size: 24px; color: #f56c6c; font-weight: bold;">
            ¥{{ currentOrder?.finalAmount || 0 }}
          </span>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-radio-group v-model="payForm.paymentMethod">
            <el-radio label="cash">现金</el-radio>
            <el-radio label="wechat">微信</el-radio>
            <el-radio label="alipay">支付宝</el-radio>
            <el-radio label="balance" :disabled="!currentOrder?.userId">余额</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleConfirmPay">确认收款</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderById, endOrder, payOrder, cancelOrder } from '@/api/order'
import { getAllRooms } from '@/api/room'
import { onMessage, offMessage } from '@/utils/websocket'

const statusMap = {
  pending: '待开始',
  in_progress: '进行中',
  pending_payment: '待支付',
  completed: '已完成',
  cancelled: '已取消'
}

const paymentMethodMap = {
  cash: '现金',
  wechat: '微信',
  alipay: '支付宝',
  balance: '余额'
}

const loading = ref(false)
const submitLoading = ref(false)
const detailVisible = ref(false)
const payVisible = ref(false)
const searchRoomId = ref('')
const searchStatus = ref('')
const searchPaymentStatus = ref('')
const orderList = ref([])
const roomList = ref([])
const currentOrder = ref(null)

const payForm = reactive({
  paymentMethod: 'cash'
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

function handleWsOrderUpdate() {
  fetchOrderList()
}

onMounted(() => {
  fetchOrderList()
  fetchRoomList()
  onMessage('ORDER_UPDATE', handleWsOrderUpdate)
})

onUnmounted(() => {
  offMessage('ORDER_UPDATE', handleWsOrderUpdate)
})

async function fetchOrderList() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    // 空字符串会导致后端按 status/paymentStatus='' 过滤，结果为空
    if (searchRoomId.value) params.roomId = searchRoomId.value
    if (searchStatus.value) params.status = searchStatus.value
    if (searchPaymentStatus.value) params.paymentStatus = searchPaymentStatus.value

    const res = await getOrderList(params)
    orderList.value = res.data.records
    pagination.total = res.data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

async function fetchRoomList() {
  try {
    const res = await getAllRooms()
    roomList.value = res.data
  } catch (error) {
    console.error(error)
  }
}

function handleSearch() {
  pagination.page = 1
  fetchOrderList()
}

function getStatusType(status) {
  const map = {
    pending: 'info',
    in_progress: 'warning',
    pending_payment: 'danger',
    completed: 'success',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

function formatDuration(minutes) {
  if (!minutes) return '-'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`
}

async function handleView(row) {
  try {
    const res = await getOrderById(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error(error)
  }
}

async function handleEnd(row) {
  await ElMessageBox.confirm('确定要结台吗？', '提示', { type: 'warning' })
  try {
    const res = await endOrder(row.id)
    ElMessage.success(`结台成功，费用：¥${res.data.finalAmount}`)
    fetchOrderList()
  } catch (error) {
    console.error(error)
  }
}

function handlePay(row) {
  currentOrder.value = row
  payForm.paymentMethod = 'cash'
  payVisible.value = true
}

async function handleConfirmPay() {
  submitLoading.value = true
  try {
    await payOrder(currentOrder.value.id, {
      paymentMethod: payForm.paymentMethod
    })
    ElMessage.success('收款成功')
    payVisible.value = false
    fetchOrderList()
  } catch (error) {
    console.error(error)
  } finally {
    submitLoading.value = false
  }
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定要取消该订单吗？', '提示', { type: 'warning' })
  try {
    await cancelOrder(row.id)
    ElMessage.success('取消成功')
    fetchOrderList()
  } catch (error) {
    console.error(error)
  }
}

function formatAmount(value) {
  return Number(value || 0).toFixed(2)
}
</script>

<style lang="scss" scoped>
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.goods-section {
  margin-top: 20px;
}

.goods-title {
  margin-bottom: 12px;
  font-weight: 600;
  color: #333;
}
</style>
