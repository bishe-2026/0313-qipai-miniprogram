"use strict";
Object.defineProperty(exports, Symbol.toStringTag, { value: "Module" });
const common_vendor = require("./common/vendor.js");
const utils_websocket = require("./utils/websocket.js");
if (!Math) {
  "./pages/index/index.js";
  "./pages/room/detail.js";
  "./pages/reservation/create.js";
  "./pages/reservation/list.js";
  "./pages/order/list.js";
  "./pages/order/detail.js";
  "./pages/order/products.js";
  "./pages/order/pay.js";
  "./pages/my/index.js";
}
const _sfc_main = {
  onLaunch() {
    console.log("App Launch");
    utils_websocket.initWebSocket();
  },
  onShow() {
    console.log("App Show");
  },
  onHide() {
    console.log("App Hide");
  },
  onUnload() {
    utils_websocket.closeWebSocket();
  }
};
function createApp() {
  const app = common_vendor.createSSRApp(_sfc_main);
  const pinia = common_vendor.createPinia();
  app.use(pinia);
  return { app };
}
createApp().app.mount("#app");
exports.createApp = createApp;
