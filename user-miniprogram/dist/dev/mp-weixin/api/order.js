"use strict";
const api_request = require("./request.js");
function getMyOrders() {
  return api_request.get("/orders/my");
}
function getOrderById(id) {
  return api_request.get(`/orders/${id}`);
}
function createOrder(data) {
  return api_request.post("/orders", data);
}
function calculateOrderAmount(id) {
  return api_request.get(`/orders/${id}/calculate`);
}
function endOrder(id) {
  return api_request.post(`/orders/${id}/end`);
}
function payOrder(id, data) {
  return api_request.post(`/orders/${id}/pay`, data);
}
function addOrderItem(id, data) {
  return api_request.post(`/orders/${id}/items`, data);
}
function deleteOrderItem(id, itemId) {
  return api_request.del(`/orders/${id}/items/${itemId}`);
}
exports.addOrderItem = addOrderItem;
exports.calculateOrderAmount = calculateOrderAmount;
exports.createOrder = createOrder;
exports.deleteOrderItem = deleteOrderItem;
exports.endOrder = endOrder;
exports.getMyOrders = getMyOrders;
exports.getOrderById = getOrderById;
exports.payOrder = payOrder;
