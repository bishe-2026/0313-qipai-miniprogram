import { post, get } from './request'

export function wxLogin(data) {
  return post('/auth/wx-login', data)
}

export function getCurrentUser() {
  return get('/auth/current')
}
