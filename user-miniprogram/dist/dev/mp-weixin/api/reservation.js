"use strict";
const api_request = require("./request.js");
function getMyReservations() {
  return api_request.get("/reservations/my");
}
function createReservation(data) {
  return api_request.post("/reservations", data);
}
function cancelReservation(id) {
  return api_request.del(`/reservations/${id}`);
}
function getBookedSlots(roomId, date) {
  return api_request.get(`/reservations/public/room/${roomId}/slots`, { date });
}
exports.cancelReservation = cancelReservation;
exports.createReservation = createReservation;
exports.getBookedSlots = getBookedSlots;
exports.getMyReservations = getMyReservations;
