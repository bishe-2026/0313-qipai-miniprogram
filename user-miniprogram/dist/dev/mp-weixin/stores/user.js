"use strict";
const common_vendor = require("../common/vendor.js");
const api_auth = require("../api/auth.js");
function getDeviceId() {
  let deviceId = common_vendor.index.getStorageSync("device_id");
  if (!deviceId) {
    deviceId = "device_" + Date.now() + "_" + Math.random().toString(36).substr(2, 9);
    common_vendor.index.setStorageSync("device_id", deviceId);
  }
  return deviceId;
}
const useUserStore = common_vendor.defineStore("user", () => {
  const token = common_vendor.ref(common_vendor.index.getStorageSync("user_token") || "");
  const userInfo = common_vendor.ref(JSON.parse(common_vendor.index.getStorageSync("user_info") || "{}"));
  const isLoggedIn = common_vendor.computed(() => !!token.value);
  async function login(loginData) {
    const res = await api_auth.wxLogin(loginData);
    token.value = res.data.token;
    userInfo.value = res.data;
    common_vendor.index.setStorageSync("user_token", res.data.token);
    common_vendor.index.setStorageSync("user_info", JSON.stringify(res.data));
    return res;
  }
  async function fetchUserInfo() {
    if (!token.value)
      return;
    try {
      const res = await api_auth.getCurrentUser();
      userInfo.value = res.data;
      common_vendor.index.setStorageSync("user_info", JSON.stringify(res.data));
    } catch (error) {
      console.error(error);
    }
  }
  function logout() {
    token.value = "";
    userInfo.value = {};
    common_vendor.index.removeStorageSync("user_token");
    common_vendor.index.removeStorageSync("user_info");
  }
  return {
    token,
    userInfo,
    isLoggedIn,
    login,
    fetchUserInfo,
    logout
  };
});
exports.getDeviceId = getDeviceId;
exports.useUserStore = useUserStore;
