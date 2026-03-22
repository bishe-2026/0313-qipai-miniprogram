import request from './request'

export function getOrderList(params) {
  return request.get('/orders', { params })
}

export function getOrderById(id) {
  return request.get(`/orders/${id}`)
}

export function createOrder(data) {
  return request.post('/orders', data)
}

export function endOrder(id) {
  return request.post(`/orders/${id}/end`)
}

export function payOrder(id, data) {
  return request.post(`/orders/${id}/pay`, data)
}

export function cancelOrder(id) {
  return request.post(`/orders/${id}/cancel`)
}

export function getActiveOrderByRoom(roomId) {
  return request.get(`/orders/room/${roomId}/active`)
}

export function calculateOrderAmount(id) {
  return request.get(`/orders/${id}/calculate`)
}

export function getOrderItems(id) {
  return request.get(`/orders/${id}/items`)
}

export function addOrderItem(id, data) {
  return request.post(`/orders/${id}/items`, data)
}

export function updateOrderItem(id, itemId, data) {
  return request.put(`/orders/${id}/items/${itemId}`, data)
}

export function deleteOrderItem(id, itemId) {
  return request.delete(`/orders/${id}/items/${itemId}`)
}
