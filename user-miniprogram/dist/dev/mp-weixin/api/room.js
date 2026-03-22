"use strict";
const api_request = require("./request.js");
function getRoomStatus() {
  return api_request.get("/rooms/public/status");
}
function getRoomById(id) {
  return api_request.get(`/rooms/${id}`);
}
exports.getRoomById = getRoomById;
exports.getRoomStatus = getRoomStatus;
