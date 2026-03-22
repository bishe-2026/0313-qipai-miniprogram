import { get } from './request'

export function getRoomList(params) {
  return get('/rooms', params)
}

export function getRoomStatus() {
  return get('/rooms/public/status')
}

export function getRoomById(id) {
  return get(`/rooms/${id}`)
}
