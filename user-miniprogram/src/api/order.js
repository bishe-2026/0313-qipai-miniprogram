import { get, post, put, del } from './request'

export function getMyOrders() {
  return get('/orders/my')
}

export function getOrderById(id) {
  return get(`/orders/${id}`)
}

export function createOrder(data) {
  return post('/orders', data)
}

export function calculateOrderAmount(id) {
  return get(`/orders/${id}/calculate`)
}

export function endOrder(id) {
  return post(`/orders/${id}/end`)
}

export function payOrder(id, data) {
  return post(`/orders/${id}/pay`, data)
}

export function getOrderItems(id) {
  return get(`/orders/${id}/items`)
}

export function addOrderItem(id, data) {
  return post(`/orders/${id}/items`, data)
}

export function updateOrderItem(id, itemId, data) {
  return put(`/orders/${id}/items/${itemId}`, data)
}

export function deleteOrderItem(id, itemId) {
  return del(`/orders/${id}/items/${itemId}`)
}
