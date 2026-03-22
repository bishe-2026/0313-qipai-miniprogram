<template>
  <view class="reservation-create">
    <view class="room-info card" v-if="room">
      <view class="room-header">
        <text class="room-name">{{ room.name }}</text>
        <text class="room-price">¥{{ room.hourlyRate }}/小时</text>
      </view>
      <text class="room-type">{{ typeMap[room.type] }} · {{ room.capacity }}人</text>
    </view>

    <view class="form-card card">
      <view class="form-item">
        <text class="form-label">预约日期</text>
        <picker mode="date" :value="form.date" :start="minDate" @change="onDateChange">
          <view class="picker-value">
            <text>{{ form.date || '请选择日期' }}</text>
            <text class="arrow">›</text>
          </view>
        </picker>
      </view>

      <!-- 时间段可视化 -->
      <view class="form-item" v-if="form.date">
        <text class="form-label">选择时段</text>
        <view class="time-slots-container">
          <view class="selection-tip">
            <text>先点击开始时段，再点击结束时段，可连续多选中间区间；点击已选区间可重新选择</text>
          </view>
          <view class="slots-legend">
            <view class="legend-item">
              <view class="legend-dot available"></view>
              <text>可选</text>
            </view>
            <view class="legend-item">
              <view class="legend-dot booked"></view>
              <text>已预约</text>
            </view>
            <view class="legend-item">
              <view class="legend-dot selected"></view>
              <text>已选</text>
            </view>
          </view>
          <view class="time-slots" v-if="!slotsLoading">
            <view
              v-for="slot in timeSlots"
              :key="slot.hour"
              :class="['time-slot', slot.state]"
              @click="onSlotClick(slot)"
            >
              <text class="slot-time">{{ slot.label }}</text>
            </view>
          </view>
          <view class="slots-loading" v-else>
            <text>加载中...</text>
          </view>
        </view>
      </view>

      <view class="form-item">
        <text class="form-label">开始时间</text>
        <view class="selected-range" :class="{ placeholder: !form.startTime }">
          <text v-if="form.startTime">{{ form.startTime }}</text>
          <text v-else>请先选择开始时段</text>
        </view>
        <text class="range-meta" v-if="selectionStepText">{{ selectionStepText }}</text>
      </view>

      <view class="form-item">
        <text class="form-label">结束时间</text>
        <view class="selected-range" :class="{ placeholder: !form.endTime }">
          <text v-if="form.endTime">{{ form.endTime }}</text>
          <text v-else>请选择结束时段</text>
        </view>
        <text class="range-meta" v-if="duration > 0">当前已选择 {{ duration }} 小时</text>
      </view>

      <view class="conflict-tip" v-if="hasConflict">
        <text>所选时段与已有预约冲突，请重新选择</text>
      </view>

      <view class="form-item">
        <text class="form-label">备注</text>
        <textarea 
          class="textarea" 
          v-model="form.remark" 
          placeholder="请输入备注信息（选填）"
          maxlength="200"
        />
      </view>
    </view>

    <view class="summary-card card" v-if="duration > 0">
      <view class="summary-row">
        <text class="label">预计时长</text>
        <text class="value">{{ duration }}小时</text>
      </view>
      <view class="summary-row">
        <text class="label">预计费用</text>
        <text class="value price">¥{{ estimatedPrice }}</text>
      </view>
      <text class="tip">* 实际费用以结账时为准</text>
    </view>

    <view class="action-bar">
      <button class="submit-btn" :class="{ disabled: !canSubmit }" @click="handleSubmit">
        <text class="submit-btn-text">确认预约</text>
      </button>
    </view>
  </view>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { getRoomById } from '@/api/room'
import { createReservation, getBookedSlots } from '@/api/reservation'

const typeMap = { mahjong: '麻将房', poker: '棋牌房', vip: 'VIP包间' }
const OPEN_HOUR = 10
const CLOSE_HOUR = 24

const room = ref(null)
const roomId = ref('')
const slotsLoading = ref(false)
const bookedSlots = ref([])
const selectedHours = ref([])
const anchorHour = ref(null)

const form = reactive({
  date: '',
  startTime: '',
  endTime: '',
  remark: ''
})

const minDate = new Date().toISOString().split('T')[0]

const timeSlots = computed(() => {
  const slots = []
  for (let h = OPEN_HOUR; h < CLOSE_HOUR; h++) {
    const label = `${String(h).padStart(2, '0')}:00`
    const nextLabel = `${String(h + 1).padStart(2, '0')}:00`
    let state = getSlotBaseState(h)

    if (state === 'available' && selectedHours.value.includes(h)) {
      state = 'selected'
    }

    slots.push({ hour: h, label, nextLabel, state })
  }
  return slots
})

const hasConflict = computed(() => {
  if (!form.startTime || !form.endTime) return false
  const selStart = parseTimeToMinutes(form.startTime)
  const selEnd = parseTimeToMinutes(form.endTime)
  if (selEnd <= selStart) return false
  for (const booked of bookedSlots.value) {
    const bStart = parseTimeToMinutes(booked.startTime)
    const bEnd = parseTimeToMinutes(booked.endTime)
    if (selStart < bEnd && selEnd > bStart) return true
  }
  return false
})

const duration = computed(() => {
  if (!form.startTime || !form.endTime) return 0
  const start = form.startTime.split(':').map(Number)
  const end = form.endTime.split(':').map(Number)
  const startMinutes = start[0] * 60 + start[1]
  const endMinutes = end[0] * 60 + end[1]
  if (endMinutes <= startMinutes) return 0
  return Math.ceil((endMinutes - startMinutes) / 60)
})

const estimatedPrice = computed(() => {
  if (!room.value || duration.value <= 0) return 0
  return (room.value.hourlyRate * duration.value).toFixed(2)
})

const canSubmit = computed(() => {
  return form.date && form.startTime && form.endTime && duration.value > 0 && !hasConflict.value
})

const selectionStepText = computed(() => {
  if (!form.date) return ''
  if (anchorHour.value === null) return '请在上方先选择开始时段，再选择结束时段'
  if (selectedHours.value.length <= 1) return '已选开始时段，请继续选择结束时段'
  return '已完成连续多选，点击已选区间可重选'
})

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  roomId.value = currentPage.options.roomId
  fetchRoomDetail()
})

watch(() => form.date, (newDate) => {
  if (newDate) {
    fetchBookedSlots()
  }
})

function parseTimeToMinutes(timeStr) {
  const parts = timeStr.split(':').map(Number)
  return parts[0] * 60 + parts[1]
}

function getSlotBaseState(hour) {
  const slotStart = hour * 60
  const slotEnd = (hour + 1) * 60

  for (const booked of bookedSlots.value) {
    const bStart = parseTimeToMinutes(booked.startTime)
    const bEnd = parseTimeToMinutes(booked.endTime)
    if (slotStart < bEnd && slotEnd > bStart) {
      return 'booked'
    }
  }

  if (form.date === minDate) {
    const now = new Date()
    const currentMinutes = now.getHours() * 60 + now.getMinutes()
    if (slotEnd <= currentMinutes) {
      return 'past'
    }
  }

  return 'available'
}

function buildHourRange(startHour, endHour) {
  const hours = []
  for (let h = startHour; h <= endHour; h++) {
    hours.push(h)
  }
  return hours
}

function syncSelectedRange(hours) {
  if (!hours.length) {
    clearSelection()
    return
  }

  const sortedHours = [...hours].sort((a, b) => a - b)
  selectedHours.value = sortedHours
  anchorHour.value = sortedHours[0]
  form.startTime = minutesToTime(sortedHours[0] * 60)
  form.endTime = minutesToTime((sortedHours[sortedHours.length - 1] + 1) * 60)
}

function clearSelection() {
  selectedHours.value = []
  anchorHour.value = null
  form.startTime = ''
  form.endTime = ''
}

async function fetchRoomDetail() {
  try {
    const res = await getRoomById(roomId.value)
    room.value = res.data
  } catch (error) {
    console.error(error)
  }
}

async function fetchBookedSlots() {
  slotsLoading.value = true
  try {
    const res = await getBookedSlots(roomId.value, form.date)
    bookedSlots.value = res.data || []
  } catch (error) {
    console.error(error)
    bookedSlots.value = []
  } finally {
    slotsLoading.value = false
  }
}

function minutesToTime(minutes) {
  const h = Math.floor(minutes / 60)
  const m = minutes % 60
  return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`
}

function hasUnavailableHour(startHour, endHour) {
  for (let h = startHour; h <= endHour; h++) {
    const state = getSlotBaseState(h)
    if (state === 'booked' || state === 'past') {
      return true
    }
  }
  return false
}

function onSlotClick(slot) {
  if (slot.state === 'booked' || slot.state === 'past') return

  if (slot.state === 'selected') {
    clearSelection()
    return
  }

  if (!selectedHours.value.length) {
    anchorHour.value = slot.hour
    syncSelectedRange([slot.hour])
    return
  }

  const startHour = Math.min(anchorHour.value, slot.hour)
  const endHour = Math.max(anchorHour.value, slot.hour)

  if (hasUnavailableHour(startHour, endHour)) {
    uni.showToast({ title: '所选区间包含不可用时段，请重新选择', icon: 'none' })
    return
  }

  syncSelectedRange(buildHourRange(startHour, endHour))
}

function onDateChange(e) {
  form.date = e.detail.value
  clearSelection()
}

function buildReservationDateTime(dateStr, timeStr) {
  if (timeStr === '24:00') {
    const nextDay = new Date(`${dateStr}T00:00:00`)
    nextDay.setDate(nextDay.getDate() + 1)
    const year = nextDay.getFullYear()
    const month = String(nextDay.getMonth() + 1).padStart(2, '0')
    const day = String(nextDay.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}T00:00:00`
  }
  return `${dateStr}T${timeStr}:00`
}

async function handleSubmit() {
  if (!canSubmit.value) return

  try {
    uni.showLoading({ title: '提交中...' })
    
    const startTime = buildReservationDateTime(form.date, form.startTime)
    const endTime = buildReservationDateTime(form.date, form.endTime)
    
    await createReservation({
      roomId: roomId.value,
      startTime,
      endTime,
      remark: form.remark
    })
    
    uni.hideLoading()
    uni.showToast({ title: '预约成功', icon: 'success' })
    
    setTimeout(() => {
      uni.switchTab({ url: '/pages/reservation/list' })
    }, 1500)
  } catch (error) {
    uni.hideLoading()
    console.error(error)
  }
}
</script>

<style lang="scss" scoped>
.reservation-create {
  min-height: 100vh;
  background: #f5f5f5;
  padding: 20rpx;
  padding-bottom: calc(180rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(180rpx + env(safe-area-inset-bottom));
}

.room-info {
  .room-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 12rpx;

    .room-name {
      font-size: 34rpx;
      font-weight: bold;
      color: #333;
    }

    .room-price {
      font-size: 32rpx;
      color: #f56c6c;
      font-weight: bold;
    }
  }

  .room-type {
    font-size: 26rpx;
    color: #999;
  }
}

.form-card {
  .form-item {
    padding: 24rpx 0;
    border-bottom: 1rpx solid #f5f5f5;

    &:last-child {
      border-bottom: none;
    }

    .form-label {
      font-size: 28rpx;
      color: #333;
      display: block;
      margin-bottom: 16rpx;
    }

    .picker-value {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16rpx 20rpx;
      background: #f5f5f5;
      border-radius: 12rpx;

      text {
        font-size: 28rpx;
        color: #666;
      }

      .arrow {
        color: #ccc;
        font-size: 32rpx;
      }
    }

    .textarea {
      width: 100%;
      height: 160rpx;
      padding: 16rpx 20rpx;
      background: #f5f5f5;
      border-radius: 12rpx;
      font-size: 28rpx;
      box-sizing: border-box;
    }
  }
}

.time-slots-container {
  .selection-tip {
    margin-bottom: 16rpx;

    text {
      font-size: 24rpx;
      color: #667eea;
      line-height: 1.6;
    }
  }

  .slots-legend {
    display: flex;
    gap: 24rpx;
    margin-bottom: 20rpx;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8rpx;

      text {
        font-size: 22rpx;
        color: #999;
      }

      .legend-dot {
        width: 20rpx;
        height: 20rpx;
        border-radius: 4rpx;

        &.available {
          background: #e8f5e9;
          border: 1rpx solid #66bb6a;
        }
        &.booked {
          background: #ffebee;
          border: 1rpx solid #ef5350;
        }
        &.selected {
          background: #e3f2fd;
          border: 1rpx solid #42a5f5;
        }
      }
    }
  }

  .time-slots {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 12rpx;
  }

  .slots-loading {
    text-align: center;
    padding: 40rpx 0;
    color: #999;
    font-size: 26rpx;
  }

  .time-slot {
    display: flex;
    align-items: center;
    justify-content: center;
    padding: 20rpx 0;
    border-radius: 12rpx;
    transition: all 0.2s;

    .slot-time {
      font-size: 24rpx;
      font-weight: 500;
    }

    &.available {
      background: #e8f5e9;
      border: 1rpx solid #c8e6c9;
      color: #2e7d32;

      &:active {
        transform: scale(0.96);
      }
    }

    &.booked {
      background: #ffebee;
      border: 1rpx solid #ffcdd2;
      color: #c62828;
      opacity: 0.7;
    }

    &.past {
      background: #f5f5f5;
      border: 1rpx solid #e0e0e0;
      color: #bdbdbd;
    }

    &.selected {
      background: #e3f2fd;
      border: 2rpx solid #42a5f5;
      color: #1565c0;
    }
  }
}

.selected-range {
  padding: 20rpx 24rpx;
  background: #f5f7ff;
  border: 1rpx solid #dbe4ff;
  border-radius: 12rpx;

  text {
    font-size: 28rpx;
    color: #333;
    line-height: 1.5;
  }

  &.placeholder {
    text {
      color: #999;
    }
  }
}

.range-meta {
  margin-top: 12rpx;
  display: block;
  font-size: 24rpx;
  color: #667eea;
  line-height: 1.6;
}

.conflict-tip {
  padding: 16rpx 20rpx;
  background: #fff3e0;
  border-radius: 8rpx;
  margin-top: 12rpx;

  text {
    font-size: 24rpx;
    color: #e65100;
  }
}

.summary-card {
  .summary-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16rpx;

    .label {
      font-size: 28rpx;
      color: #666;
    }

    .value {
      font-size: 28rpx;
      color: #333;

      &.price {
        font-size: 36rpx;
        color: #f56c6c;
        font-weight: bold;
      }
    }
  }

  .tip {
    font-size: 24rpx;
    color: #999;
    display: block;
    margin-top: 16rpx;
  }
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 20rpx 30rpx;
  padding-bottom: calc(32rpx + constant(safe-area-inset-bottom));
  padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
  background: #fff;
  box-shadow: 0 -4rpx 20rpx rgba(0, 0, 0, 0.05);
}

.submit-btn {
  width: 100%;
  height: 96rpx;
  padding: 0;
  margin: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  border-radius: 24rpx;
  background: linear-gradient(135deg, #5b6be0 0%, #8b5cf6 100%);
  box-shadow: 0 10rpx 24rpx rgba(91, 107, 224, 0.28);
  box-sizing: border-box;
  transition: all 0.2s ease;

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

.submit-btn-text {
  font-size: 32rpx;
  line-height: 1;
  font-weight: 700;
  color: rgba(255, 255, 255, 0.98);
  text-align: center;
}

.submit-btn.disabled .submit-btn-text {
  color: rgba(255, 255, 255, 0.78);
}

.submit-btn[disabled] {
  opacity: 1;
}

.time-slot {
  &.selected {
    box-shadow: 0 6rpx 14rpx rgba(66, 165, 245, 0.18);
  }
}
</style>
