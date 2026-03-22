"use strict";
const api_request = require("./request.js");
function getPublicProducts(params = {}) {
  return api_request.get("/products/public/list", params);
}
exports.getPublicProducts = getPublicProducts;
