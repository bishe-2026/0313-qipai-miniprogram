"use strict";
const common_vendor = require("../../common/vendor.js");
const api_order = require("../../api/order.js");
const utils_websocket = require("../../utils/websocket.js");
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const statusMap = {
      pending: "待开始",
      in_progress: "进行中",
      pending_payment: "待支付",
      completed: "已完成",
      cancelled: "已取消"
    };
    const order = common_vendor.ref(null);
    const orderId = common_vendor.ref("");
    let refreshTimer = null;
    const currentDuration = common_vendor.computed(() => {
      if (!order.value || !order.value.startTime)
        return 0;
      if (order.value.duration)
        return order.value.duration;
      const start = new Date(order.value.startTime);
      const now = /* @__PURE__ */ new Date();
      return Math.floor((now - start) / 6e4);
    });
    const currentAmount = common_vendor.computed(() => {
      if (!order.value || !order.value.room)
        return 0;
      const hours = Math.ceil(currentDuration.value / 60);
      return (order.value.room.hourlyRate * hours).toFixed(2);
    });
    const currentFinalAmount = common_vendor.computed(() => {
      if (!order.value)
        return 0;
      const goodsAmount = Number(order.value.goodsAmount || 0);
      return (Number(currentAmount.value) * (order.value.discount || 1) + goodsAmount).toFixed(2);
    });
    function handleWsOrderUpdate() {
      fetchOrderDetail();
    }
    common_vendor.onMounted(() => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      orderId.value = currentPage.options.id;
      fetchOrderDetail();
      utils_websocket.onWsMessage("ORDER_UPDATE", handleWsOrderUpdate);
      refreshTimer = setInterval(() => {
        var _a;
        if (((_a = order.value) == null ? void 0 : _a.status) === "in_progress") {
          fetchOrderDetail();
        }
      }, 6e4);
    });
    common_vendor.onUnmounted(() => {
      utils_websocket.offWsMessage("ORDER_UPDATE", handleWsOrderUpdate);
      if (refreshTimer) {
        clearInterval(refreshTimer);
      }
    });
    async function fetchOrderDetail() {
      var _a;
      try {
        const res = ((_a = order.value) == null ? void 0 : _a.status) === "in_progress" ? await api_order.calculateOrderAmount(orderId.value) : await api_order.getOrderById(orderId.value);
        order.value = res.data;
      } catch (error) {
        console.error(error);
      }
    }
    function formatDateTime(dateStr) {
      if (!dateStr)
        return "";
      const date = new Date(dateStr);
      return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")} ${String(date.getHours()).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
    }
    function formatDuration(minutes) {
      if (!minutes)
        return "0分钟";
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`;
    }
    function formatAmount(value) {
      return Number(value || 0).toFixed(2);
    }
    async function handleEnd() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要结束使用吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({ title: "结算中..." });
              const result = await api_order.endOrder(orderId.value);
              order.value = result.data;
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({ title: "结算成功", icon: "success" });
            } catch (error) {
              common_vendor.index.hideLoading();
              console.error(error);
            }
          }
        }
      });
    }
    function goToPay() {
      common_vendor.index.navigateTo({ url: `/pages/order/pay?id=${orderId.value}` });
    }
    function goToProducts() {
      common_vendor.index.navigateTo({ url: `/pages/order/products?id=${orderId.value}` });
    }
    function handleDeleteItem(item) {
      common_vendor.index.showModal({
        title: "提示",
        content: `确定删除商品“${item.productName}”吗？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({ title: "处理中..." });
              const result = await api_order.deleteOrderItem(orderId.value, item.id);
              order.value = result.data;
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({ title: "已删除", icon: "success" });
            } catch (error) {
              common_vendor.index.hideLoading();
              console.error(error);
            }
          }
        }
      });
    }
    return (_ctx, _cache) => {
      var _a, _b;
      return common_vendor.e({
        a: order.value
      }, order.value ? common_vendor.e({
        b: common_vendor.t(statusMap[order.value.status]),
        c: order.value.status === "in_progress"
      }, order.value.status === "in_progress" ? {
        d: common_vendor.t(formatDuration(currentDuration.value))
      } : {}, {
        e: common_vendor.n(order.value.status),
        f: common_vendor.t(order.value.orderNo),
        g: common_vendor.t((_a = order.value.room) == null ? void 0 : _a.name),
        h: common_vendor.t(formatDateTime(order.value.startTime)),
        i: order.value.endTime
      }, order.value.endTime ? {
        j: common_vendor.t(formatDateTime(order.value.endTime))
      } : {}, {
        k: common_vendor.t(formatDuration(order.value.duration || currentDuration.value)),
        l: common_vendor.t((_b = order.value.room) == null ? void 0 : _b.hourlyRate),
        m: common_vendor.t(formatAmount(order.value.amount || currentAmount.value)),
        n: common_vendor.t(formatAmount(order.value.goodsAmount)),
        o: common_vendor.t(((order.value.discount || 1) * 100).toFixed(0)),
        p: common_vendor.t(formatAmount(order.value.finalAmount || currentFinalAmount.value)),
        q: ["in_progress", "pending_payment"].includes(order.value.status)
      }, ["in_progress", "pending_payment"].includes(order.value.status) ? {
        r: common_vendor.o(goToProducts, "06")
      } : {}, {
        s: order.value.items && order.value.items.length > 0
      }, order.value.items && order.value.items.length > 0 ? {
        t: common_vendor.f(order.value.items, (item, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(item.productName),
            b: common_vendor.t(formatAmount(item.unitPrice)),
            c: common_vendor.t(item.quantity),
            d: common_vendor.t(formatAmount(item.amount))
          }, ["in_progress", "pending_payment"].includes(order.value.status) ? {
            e: common_vendor.o(($event) => handleDeleteItem(item), item.id)
          } : {}, {
            f: item.id
          });
        }),
        v: ["in_progress", "pending_payment"].includes(order.value.status)
      } : {}, {
        w: order.value.status === "in_progress"
      }, order.value.status === "in_progress" ? {
        x: common_vendor.o(goToProducts, "8c"),
        y: common_vendor.o(handleEnd, "d7")
      } : {}, {
        z: order.value.status === "pending_payment"
      }, order.value.status === "pending_payment" ? {
        A: common_vendor.o(goToProducts, "2b"),
        B: common_vendor.o(goToPay, "b8")
      } : {}) : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-5511cfa9"]]);
wx.createPage(MiniProgramPage);
