import request from './request'

export function getUserList(params) {
  return request.get('/users', { params })
}

export function getUserById(id) {
  return request.get(`/users/${id}`)
}

export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

// 会员等级
export function getMemberLevels() {
  return request.get('/member-levels')
}

export function createMemberLevel(data) {
  return request.post('/member-levels', data)
}

export function updateMemberLevel(id, data) {
  return request.put(`/member-levels/${id}`, data)
}

export function deleteMemberLevel(id) {
  return request.delete(`/member-levels/${id}`)
}
