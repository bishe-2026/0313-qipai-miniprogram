import request from './request'

export function getStatsOverview() {
  return request.get('/stats/overview')
}

export function getRevenueTrend(days) {
  return request.get('/stats/revenue', { params: { days } })
}

export function getRoomUsageStats(startDate, endDate) {
  return request.get('/stats/room-usage', { params: { startDate, endDate } })
}

export function getPeakHoursStats() {
  return request.get('/stats/peak-hours')
}

export function getReservationOverview(days) {
  return request.get('/stats/reservation-overview', { params: { days } })
}
