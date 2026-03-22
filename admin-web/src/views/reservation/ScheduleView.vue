<template>
  <div class="schedule-container">
    <div class="header">
      <h2>包间预约情况表</h2>
      <div class="date-picker">
        <el-date-picker
          v-model="currentDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          @change="fetchSchedule"
          :clearable="false"
        />
        <el-button type="primary" @click="fetchSchedule" style="margin-left: 10px;">
          <el-icon><Refresh /></el-icon> 刷新
        </el-button>
      </div>
      <div class="legend">
        <span class="legend-item"><span class="color-box pending"></span> 待确认</span>
        <span class="legend-item"><span class="color-box confirmed"></span> 已确认</span>
      </div>
    </div>

    <el-card class="schedule-card" v-loading="loading">
      <div class="schedule-wrapper">
        <!-- 时间轴头部 -->
        <div class="timeline-header">
          <div class="room-col-header">包间</div>
          <div class="time-col-header">
            <div v-for="hour in hours" :key="hour" class="hour-tick">
              {{ hour }}:00
            </div>
          </div>
        </div>

        <!-- 房间日程行 -->
        <div class="timeline-body">
          <div v-if="scheduleData.length === 0" class="empty-state">
            暂无包间数据
          </div>
          <div v-for="room in scheduleData" :key="room.roomId" class="room-row">
            <div class="room-name">
              <strong>{{ room.roomName }}</strong>
            </div>
            <div class="time-track" ref="timeTracks">
              <!-- 背景网格线 -->
              <div v-for="hour in hours" :key="'bg-'+hour" class="hour-bg"></div>
              
              <!-- 预约块 -->
              <el-tooltip
                v-for="slot in room.slots"
                :key="slot.id"
                effect="dark"
                placement="top"
              >
                <template #content>
                  <div>
                    <p>时间: {{ slot.startTime }} - {{ slot.endTime }}</p>
                    <p>状态: {{ getStatusText(slot.status) }}</p>
                    <p v-if="slot.userName">用户: {{ slot.userName }} ({{ slot.userPhone }})</p>
                  </div>
                </template>
                <div 
                  class="reservation-block" 
                  :class="slot.status"
                  :style="getBlockStyle(slot.startTime, slot.endTime)"
                >
                  <span class="block-text">{{ slot.startTime }} - {{ slot.endTime }}</span>
                </div>
              </el-tooltip>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getReservationSchedule } from '@/api/reservation'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

const currentDate = ref(new Date().toISOString().split('T')[0])
const loading = ref(false)
const scheduleData = ref([])

// 定义展示的时间范围 (8:00 到 24:00)
const START_HOUR = 8
const END_HOUR = 24
const hours = Array.from({ length: END_HOUR - START_HOUR + 1 }, (_, i) => i + START_HOUR)

onMounted(() => {
  fetchSchedule()
})

const fetchSchedule = async () => {
  if (!currentDate.value) return
  loading.value = true
  try {
    const res = await getReservationSchedule(currentDate.value)
    if (res.code === 200) {
      scheduleData.value = res.data
    } else {
      ElMessage.error(res.message || '获取排期失败')
    }
  } catch (error) {
    console.error('获取排期出错:', error)
    ElMessage.error('获取排期出错')
  } finally {
    loading.value = false
  }
}

// 计算时间块的在时间轴上的左边距和宽度百分比
const getBlockStyle = (start, end) => {
  const parseTime = (timeStr) => {
    const [h, m] = timeStr.split(':').map(Number)
    return h + m / 60
  }
  
  let startVal = parseTime(start)
  let endVal = parseTime(end)
  
  // 约束在可视范围内
  startVal = Math.max(startVal, START_HOUR)
  endVal = Math.min(endVal, END_HOUR)
  
  if (startVal >= endVal) return { display: 'none' }

  const totalHours = END_HOUR - START_HOUR
  const leftPercent = ((startVal - START_HOUR) / totalHours) * 100
  const widthPercent = ((endVal - startVal) / totalHours) * 100

  return {
    left: `${leftPercent}%`,
    width: `${widthPercent}%`
  }
}

const getStatusText = (status) => {
  const map = {
    pending: '待确认',
    confirmed: '已确认',
    cancelled: '已取消',
    completed: '已完成'
  }
  return map[status] || status
}
</script>

<style lang="scss" scoped>
.schedule-container {
  .header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
    
    h2 {
      margin: 0;
      font-size: 20px;
      color: #303133;
    }
    
    .date-picker {
      display: flex;
      align-items: center;
    }
    
    .legend {
      display: flex;
      gap: 15px;
      
      .legend-item {
        display: flex;
        align-items: center;
        font-size: 14px;
        color: #606266;
        
        .color-box {
          width: 16px;
          height: 16px;
          border-radius: 4px;
          margin-right: 6px;
          
          &.pending { background-color: #e6a23c; }
          &.confirmed { background-color: #67c23a; }
        }
      }
    }
  }

  .schedule-card {
    .schedule-wrapper {
      width: 100%;
      overflow-x: auto;
      min-width: 800px; /* 保证时间轴不会太挤压 */
    }
    
    /* 头部时间刻度 */
    .timeline-header {
      display: flex;
      border-bottom: 1px solid #ebeef5;
      background-color: #f8f9fa;
      
      .room-col-header {
        width: 150px;
        flex-shrink: 0;
        padding: 15px;
        font-weight: bold;
        color: #606266;
        border-right: 1px solid #ebeef5;
      }
      
      .time-col-header {
        flex-grow: 1;
        display: flex;
        position: relative;
        
        .hour-tick {
          flex: 1;
          padding: 15px 0;
          text-align: left;
          font-size: 13px;
          color: #909399;
          position: relative;
          text-indent: -10px; /* 刻度文字向左偏，对齐线 */
          
          &::before {
            content: '';
            position: absolute;
            left: 0;
            bottom: 0;
            height: 5px;
            width: 1px;
            background-color: #dcdfe6;
          }
        }
      }
    }
    
    /* 内容区 */
    .timeline-body {
      .empty-state {
        padding: 40px;
        text-align: center;
        color: #909399;
      }
      
      .room-row {
        display: flex;
        border-bottom: 1px solid #ebeef5;
        height: 60px;
        
        &:hover {
          background-color: #fafafa;
        }
        
        .room-name {
          width: 150px;
          flex-shrink: 0;
          padding: 0 15px;
          display: flex;
          align-items: center;
          border-right: 1px solid #ebeef5;
          color: #303133;
        }
        
        .time-track {
          flex-grow: 1;
          position: relative;
          display: flex;
          
          .hour-bg {
            flex: 1;
            border-left: 1px dashed #ebeef5;
            height: 100%;
          }
          
          .reservation-block {
            position: absolute;
            top: 10px;
            height: 40px;
            border-radius: 4px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 12px;
            color: #fff;
            box-shadow: 0 2px 4px rgba(0,0,0,0.1);
            overflow: hidden;
            white-space: nowrap;
            text-overflow: ellipsis;
            padding: 0 5px;
            cursor: pointer;
            transition: transform 0.2s, box-shadow 0.2s;
            z-index: 10;
            
            &:hover {
              transform: translateY(-2px);
              box-shadow: 0 4px 8px rgba(0,0,0,0.15);
              z-index: 11;
            }
            
            &.pending { background-color: rgba(230, 162, 60, 0.9); border: 1px solid #e6a23c; }
            &.confirmed { background-color: rgba(103, 194, 58, 0.9); border: 1px solid #67c23a; }
            
            .block-text {
              pointer-events: none;
            }
          }
        }
      }
    }
  }
}
</style>
