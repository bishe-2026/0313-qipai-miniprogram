"use strict";
const api_request = require("./request.js");
function wxLogin(data) {
  return api_request.post("/auth/wx-login", data);
}
function getCurrentUser() {
  return api_request.get("/auth/current");
}
exports.getCurrentUser = getCurrentUser;
exports.wxLogin = wxLogin;
