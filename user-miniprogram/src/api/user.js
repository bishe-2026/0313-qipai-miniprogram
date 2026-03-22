import { get, put, post } from './request'

export function getUserProfile() {
  return get('/users/profile')
}

export function updateProfile(data) {
  return put('/users/profile', data)
}

export function recharge(amount) {
  // 后端接口使用 @RequestParam amount，这里用 querystring 传参即可
  return post(`/users/recharge?amount=${encodeURIComponent(amount)}`)
}
