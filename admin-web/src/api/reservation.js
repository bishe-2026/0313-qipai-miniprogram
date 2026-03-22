import request from './request'

/** params: page, size, roomId, status, startDate, endDate (yyyy-MM-dd) */
export function getReservationList(params) {
  return request.get('/reservations', { params })
}

export function getReservationById(id) {
  return request.get(`/reservations/${id}`)
}

export function confirmReservation(id) {
  return request.put(`/reservations/${id}/confirm`)
}

export function updateReservationStatus(id, status) {
  return request.put(`/reservations/${id}/status`, null, { params: { status } })
}

export function getReservationSchedule(date) {
  return request.get('/reservations/schedule', { params: { date } })
}
