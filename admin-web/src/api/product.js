import request from './request'

export function getProductList(params) {
  return request.get('/products', { params })
}

export function getPublicProducts(params) {
  return request.get('/products/public/list', { params })
}

export function createProduct(data) {
  return request.post('/products', data)
}

export function updateProduct(id, data) {
  return request.put(`/products/${id}`, data)
}

export function updateProductStatus(id, status) {
  return request.put(`/products/${id}/status`, null, { params: { status } })
}

export function adjustProductStock(id, data) {
  return request.post(`/products/${id}/stock`, data)
}

export function getProductStockLogs(id) {
  return request.get(`/products/${id}/stock-logs`)
}
