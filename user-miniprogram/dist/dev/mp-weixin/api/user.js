"use strict";
const api_request = require("./request.js");
function recharge(amount) {
  return api_request.post(`/users/recharge?amount=${encodeURIComponent(amount)}`);
}
exports.recharge = recharge;
