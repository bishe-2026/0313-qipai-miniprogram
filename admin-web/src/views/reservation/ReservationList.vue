<template>
  <div class="page-container">
    <div class="card-box">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-select v-model="searchRoomId" placeholder="选择包间" clearable style="width: 150px">
          <el-option v-for="room in roomList" :key="room.id" :label="room.name" :value="room.id" />
        </el-select>
        <el-select v-model="searchStatus" placeholder="状态" clearable style="width: 120px">
          <el-option label="待确认" value="pending" />
          <el-option label="已确认" value="confirmed" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>

      <!-- 预约表格 -->
      <el-table :data="reservationList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="用户" width="150">
          <template #default="{ row }">
            {{ row.user?.nickname || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="包间" width="120">
          <template #default="{ row }">
            {{ row.room?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ statusMap[row.status] }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 'pending'">
              <el-button type="primary" link @click="handleConfirm(row)">确认</el-button>
              <el-button type="danger" link @click="handleCancel(row)">取消</el-button>
            </template>
            <template v-else-if="row.status === 'confirmed'">
              <el-button type="success" link @click="handleStartOrder(row)">开台</el-button>
              <el-button type="danger" link @click="handleCancel(row)">取消</el-button>
            </template>
            <span v-else class="text-muted">-</span>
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
        @size-change="fetchReservationList"
        @current-change="fetchReservationList"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReservationList, confirmReservation, updateReservationStatus } from '@/api/reservation'
import { getAllRooms } from '@/api/room'
import { createOrder } from '@/api/order'
import { onMessage, offMessage } from '@/utils/websocket'

const statusMap = {
  pending: '待确认',
  confirmed: '已确认',
  completed: '已完成',
  cancelled: '已取消'
}

const loading = ref(false)
const searchRoomId = ref('')
const searchStatus = ref('')
const reservationList = ref([])
const roomList = ref([])

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

function handleWsReservationUpdate() {
  fetchReservationList()
}

onMounted(() => {
  fetchReservationList()
  fetchRoomList()
  onMessage('RESERVATION_UPDATE', handleWsReservationUpdate)
})

onUnmounted(() => {
  offMessage('RESERVATION_UPDATE', handleWsReservationUpdate)
})

async function fetchReservationList() {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    // 空字符串会导致后端按 status='' 过滤，结果永远为空
    if (searchRoomId.value) params.roomId = searchRoomId.value
    if (searchStatus.value) params.status = searchStatus.value

    const res = await getReservationList(params)
    reservationList.value = res.data.records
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
  fetchReservationList()
}

function getStatusType(status) {
  const map = {
    pending: 'warning',
    confirmed: 'primary',
    completed: 'success',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

async function handleConfirm(row) {
  await ElMessageBox.confirm('确定要确认该预约吗？', '提示', { type: 'warning' })
  try {
    await confirmReservation(row.id)
    ElMessage.success('确认成功')
    fetchReservationList()
  } catch (error) {
    console.error(error)
  }
}

async function handleCancel(row) {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
  try {
    await updateReservationStatus(row.id, 'cancelled')
    ElMessage.success('取消成功')
    fetchReservationList()
  } catch (error) {
    console.error(error)
  }
}

async function handleStartOrder(row) {
  await ElMessageBox.confirm('确定要为该预约开台吗？', '提示', { type: 'info' })
  try {
    await createOrder({
      roomId: row.roomId,
      reservationId: row.id
    })
    ElMessage.success('开台成功')
    fetchReservationList()
  } catch (error) {
    console.error(error)
  }
}
</script>

<style lang="scss" scoped>
.pagination {
  margin-top: 20px;
  justify-content: flex-end;
}

.text-muted {
  color: #999;
}
</style>
