import request from './request'

export function getRoomList(params) {
  return request.get('/rooms', { params })
}

export function getAllRooms() {
  return request.get('/rooms/all')
}

export function getRoomById(id) {
  return request.get(`/rooms/${id}`)
}

export function createRoom(data) {
  return request.post('/rooms', data)
}

export function updateRoom(id, data) {
  return request.put(`/rooms/${id}`, data)
}

export function deleteRoom(id) {
  return request.delete(`/rooms/${id}`)
}

export function updateRoomStatus(id, status) {
  return request.put(`/rooms/${id}/status`, null, { params: { status } })
}

export function getRoomStatus() {
  return request.get('/rooms/public/status')
}
