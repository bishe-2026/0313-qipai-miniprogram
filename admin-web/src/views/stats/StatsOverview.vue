<template>
  <div class="reservation-stats-page">
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <div class="stat-card purple">
          <div class="stat-icon"><el-icon :size="32"><Calendar /></el-icon></div>
          <div class="stat-info">
            <p class="stat-value">{{ overview.todayCount ?? 0 }}</p>
            <p class="stat-label">今日预约（按到店日）</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card blue">
          <div class="stat-icon"><el-icon :size="32"><Calendar /></el-icon></div>
          <div class="stat-info">
            <p class="stat-value">{{ overview.weekCount ?? 0 }}</p>
            <p class="stat-label">近7日预约</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <div class="stat-icon"><el-icon :size="32"><Calendar /></el-icon></div>
          <div class="stat-info">
            <p class="stat-value">{{ overview.monthCount ?? 0 }}</p>
            <p class="stat-label">近30日预约</p>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <div class="stat-icon"><el-icon :size="32"><DataLine /></el-icon></div>
          <div class="stat-info">
            <p class="stat-value">{{ overview.totalCount ?? 0 }}</p>
            <p class="stat-label">累计预约</p>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="stat-cards" style="margin-top: 0">
      <el-col :span="8">
        <div class="stat-card slim">
          <p class="rate-label">确认率（已确认+已完成）</p>
          <p class="rate-value">{{ overview.confirmRate ?? 0 }}%</p>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card slim">
          <p class="rate-label">取消率</p>
          <p class="rate-value">{{ overview.cancelRate ?? 0 }}%</p>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card slim">
          <p class="rate-label">完成率</p>
          <p class="rate-value">{{ overview.completeRate ?? 0 }}%</p>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>预约趋势（按创建日）</h3>
            <el-radio-group v-model="trendDays" size="small" @change="fetchOverview">
              <el-radio-button :label="7">近7天</el-radio-button>
              <el-radio-button :label="14">近14天</el-radio-button>
              <el-radio-button :label="30">近30天</el-radio-button>
            </el-radio-group>
          </div>
          <div ref="trendChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>热门预约时段（近30天，按开始时间）</h3>
          </div>
          <div ref="peakChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>包间预约排行（近30天）</h3>
          </div>
          <div ref="roomChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="chart-card">
          <div class="chart-header">
            <h3>预约状态分布（近30天创建）</h3>
          </div>
          <div ref="statusChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>

    <el-card class="detail-card" shadow="never">
      <template #header>
        <span>预约明细（复盘）</span>
      </template>
      <div class="table-toolbar">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          value-format="YYYY-MM-DD"
          style="width: 280px"
        />
        <el-select v-model="filterRoomId" placeholder="包间" clearable style="width: 160px">
          <el-option v-for="r in roomList" :key="r.id" :label="r.name" :value="r.id" />
        </el-select>
        <el-select v-model="filterStatus" placeholder="状态" clearable style="width: 120px">
          <el-option label="待确认" value="pending" />
          <el-option label="已确认" value="confirmed" />
          <el-option label="已完成" value="completed" />
          <el-option label="已取消" value="cancelled" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
      </div>
      <el-table :data="reservationRows" v-loading="tableLoading" stripe>
        <el-table-column prop="id" label="ID" width="90" />
        <el-table-column label="用户" width="120">
          <template #default="{ row }">{{ row.user?.nickname || '-' }}</template>
        </el-table-column>
        <el-table-column label="包间" width="120">
          <template #default="{ row }">{{ row.room?.name || '-' }}</template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="170" />
        <el-table-column prop="endTime" label="结束时间" width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="170" />
      </el-table>
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pagination"
        @size-change="fetchReservationTable"
        @current-change="fetchReservationTable"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getReservationOverview } from '@/api/stats'
import { getReservationList } from '@/api/reservation'
import { getAllRooms } from '@/api/room'

const overview = ref({})
const trendDays = ref(7)
const trendChartRef = ref()
const peakChartRef = ref()
const roomChartRef = ref()
const statusChartRef = ref()
let trendChart = null
let peakChart = null
let roomChart = null
let statusChart = null

const dateRange = ref([])
const filterRoomId = ref('')
const filterStatus = ref('')
const roomList = ref([])
const reservationRows = ref([])
const tableLoading = ref(false)
const pagination = reactive({ page: 1, size: 10, total: 0 })

const statusMap = {
  pending: '待确认',
  confirmed: '已确认',
  completed: '已完成',
  cancelled: '已取消'
}

function statusText(s) {
  return statusMap[s] || s || '-'
}

function statusTagType(s) {
  const m = { pending: 'warning', confirmed: 'primary', completed: 'success', cancelled: 'info' }
  return m[s] || 'info'
}

onMounted(async () => {
  await loadRooms()
  initDefaultDateRange()
  await fetchOverview()
  await fetchReservationTable()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  peakChart?.dispose()
  roomChart?.dispose()
  statusChart?.dispose()
})

function initDefaultDateRange() {
  const end = new Date()
  const start = new Date()
  start.setDate(start.getDate() - 29)
  const fmt = (d) => {
    const y = d.getFullYear()
    const m = String(d.getMonth() + 1).padStart(2, '0')
    const day = String(d.getDate()).padStart(2, '0')
    return `${y}-${m}-${day}`
  }
  dateRange.value = [fmt(start), fmt(end)]
}

async function loadRooms() {
  try {
    const res = await getAllRooms()
    roomList.value = res.data || []
  } catch (e) {
    console.error(e)
  }
}

async function fetchOverview() {
  try {
    const res = await getReservationOverview(trendDays.value)
    overview.value = res.data || {}
    initCharts()
  } catch (e) {
    console.error(e)
  }
}

function initCharts() {
  const trendData = overview.value.reservationTrend || []
  if (!trendChartRef.value) return
  if (!trendChart) trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: trendData.map((i) => i.date) },
    yAxis: { type: 'value', minInterval: 1 },
    series: [
      {
        data: trendData.map((i) => i.count),
        type: 'line',
        smooth: true,
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.45)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        },
        lineStyle: { color: '#667eea', width: 2 },
        itemStyle: { color: '#667eea' }
      }
    ]
  })

  const peakData = overview.value.peakReservationHours || []
  if (!peakChart) peakChart = echarts.init(peakChartRef.value)
  peakChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '12%', containLabel: true },
    xAxis: {
      type: 'category',
      data: peakData.map((i) => i.hour),
      axisLabel: { rotate: 45, fontSize: 10 }
    },
    yAxis: { type: 'value', minInterval: 1 },
    dataZoom: [{ type: 'inside' }, { type: 'slider', height: 18, bottom: 0 }],
    series: [
      {
        data: peakData.map((i) => i.count),
        type: 'bar',
        barMaxWidth: 18,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#43e97b' },
            { offset: 1, color: '#38f9d7' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }
    ]
  })

  const roomData = overview.value.roomRanking || []
  if (!roomChart) roomChart = echarts.init(roomChartRef.value)
  roomChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '8%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value', minInterval: 1 },
    yAxis: {
      type: 'category',
      data: roomData.map((i) => i.roomName),
      axisLabel: { width: 90, overflow: 'truncate' }
    },
    series: [
      {
        type: 'bar',
        data: roomData.map((i) => i.count),
        barMaxWidth: 22,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ]),
          borderRadius: [0, 4, 4, 0]
        }
      }
    ]
  })

  const statusData = overview.value.statusDistribution || []
  if (!statusChart) statusChart = echarts.init(statusChartRef.value)
  statusChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['42%', '68%'],
        avoidLabelOverlap: true,
        itemStyle: { borderRadius: 8, borderColor: '#fff', borderWidth: 2 },
        label: { formatter: '{b}\n{d}%' },
        data: statusData.map((i) => ({
          name: statusText(i.status),
          value: i.count
        })),
        color: ['#E6A23C', '#409EFF', '#67C23A', '#909399']
      }
    ]
  })
}

function handleResize() {
  trendChart?.resize()
  peakChart?.resize()
  roomChart?.resize()
  statusChart?.resize()
}

function handleSearch() {
  pagination.page = 1
  fetchReservationTable()
}

async function fetchReservationTable() {
  tableLoading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size
    }
    if (filterRoomId.value) params.roomId = filterRoomId.value
    if (filterStatus.value) params.status = filterStatus.value
    if (dateRange.value?.length === 2) {
      params.startDate = dateRange.value[0]
      params.endDate = dateRange.value[1]
    }
    const res = await getReservationList(params)
    reservationRows.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    tableLoading.value = false
  }
}
</script>

<style lang="scss" scoped>
.reservation-stats-page {
  .stat-cards {
    margin-bottom: 20px;
  }

  .stat-card {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    display: flex;
    align-items: center;
    gap: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
    position: relative;
    overflow: hidden;

    &::before {
      content: '';
      position: absolute;
      top: 0;
      left: 0;
      width: 4px;
      height: 100%;
    }

    &.purple::before {
      background: linear-gradient(to bottom, #667eea, #764ba2);
    }
    &.blue::before {
      background: linear-gradient(to bottom, #4facfe, #00f2fe);
    }
    &.green::before {
      background: linear-gradient(to bottom, #43e97b, #38f9d7);
    }
    &.orange::before {
      background: linear-gradient(to bottom, #f093fb, #f5576c);
    }

    .stat-icon {
      width: 64px;
      height: 64px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      color: #fff;
    }

    &.purple .stat-icon {
      background: linear-gradient(135deg, #667eea, #764ba2);
    }
    &.blue .stat-icon {
      background: linear-gradient(135deg, #4facfe, #00f2fe);
    }
    &.green .stat-icon {
      background: linear-gradient(135deg, #43e97b, #38f9d7);
    }
    &.orange .stat-icon {
      background: linear-gradient(135deg, #f093fb, #f5576c);
    }

    .stat-info {
      .stat-value {
        font-size: 28px;
        font-weight: bold;
        color: #333;
      }
      .stat-label {
        color: #999;
        font-size: 13px;
        margin-top: 4px;
      }
    }

    &.slim {
      padding: 16px 24px;
      justify-content: center;
      flex-direction: column;
      gap: 8px;
      .rate-label {
        margin: 0;
        color: #909399;
        font-size: 14px;
      }
      .rate-value {
        margin: 0;
        font-size: 26px;
        font-weight: bold;
        color: #303133;
      }
    }
  }

  .chart-card {
    background: #fff;
    border-radius: 12px;
    padding: 20px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);

    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid #eee;

      h3 {
        font-size: 16px;
        color: #333;
        margin: 0;
      }
    }

    .chart-container {
      height: 300px;
    }
  }

  .detail-card {
    margin-top: 20px;
    border-radius: 12px;

    .table-toolbar {
      display: flex;
      flex-wrap: wrap;
      gap: 12px;
      margin-bottom: 16px;
    }

    .pagination {
      margin-top: 16px;
      justify-content: flex-end;
    }
  }
}
</style>
