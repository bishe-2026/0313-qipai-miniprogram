import { get, post, del } from './request'

export function getMyReservations() {
  return get('/reservations/my')
}

export function createReservation(data) {
  return post('/reservations', data)
}

export function cancelReservation(id) {
  return del(`/reservations/${id}`)
}

export function getBookedSlots(roomId, date) {
  return get(`/reservations/public/room/${roomId}/slots`, { date })
}
