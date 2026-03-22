"use strict";
const common_vendor = require("../common/vendor.js");
const BASE_URL = "http://localhost:8080/api";
function request(options) {
  return new Promise((resolve, reject) => {
    const token = common_vendor.index.getStorageSync("user_token");
    common_vendor.index.request({
      url: BASE_URL + options.url,
      method: options.method || "GET",
      data: options.data,
      header: {
        "Content-Type": "application/json",
        "Authorization": token ? `Bearer ${token}` : ""
      },
      success: (res) => {
        if (res.statusCode === 200) {
          if (res.data.code === 200) {
            resolve(res.data);
          } else if (res.data.code === 401) {
            common_vendor.index.removeStorageSync("user_token");
            common_vendor.index.removeStorageSync("user_info");
            common_vendor.index.showToast({ title: "请先登录", icon: "none" });
            reject(res.data);
          } else {
            common_vendor.index.showToast({ title: res.data.message || "请求失败", icon: "none" });
            reject(res.data);
          }
        } else if (res.statusCode === 401) {
          common_vendor.index.removeStorageSync("user_token");
          common_vendor.index.removeStorageSync("user_info");
          common_vendor.index.showToast({ title: "请先登录", icon: "none" });
          reject(res.data);
        } else {
          common_vendor.index.showToast({ title: "网络错误", icon: "none" });
          reject(res.data);
        }
      },
      fail: (err) => {
        common_vendor.index.showToast({ title: "网络错误", icon: "none" });
        reject(err);
      }
    });
  });
}
function get(url, data) {
  return request({ url, method: "GET", data });
}
function post(url, data) {
  return request({ url, method: "POST", data });
}
function del(url, data) {
  return request({ url, method: "DELETE", data });
}
exports.del = del;
exports.get = get;
exports.post = post;
