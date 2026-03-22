import { get } from './request'

export function getPublicProducts(params = {}) {
  return get('/products/public/list', params)
}
