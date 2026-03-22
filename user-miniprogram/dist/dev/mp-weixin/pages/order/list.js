"use strict";
const common_vendor = require("../../common/vendor.js");
const api_order = require("../../api/order.js");
const stores_user = require("../../stores/user.js");
const utils_websocket = require("../../utils/websocket.js");
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const tick = common_vendor.ref(0);
    let estimateTimer = null;
    const statusMap = {
      pending: "待开始",
      in_progress: "进行中",
      pending_payment: "待支付",
      completed: "已完成",
      cancelled: "已取消"
    };
    const orders = common_vendor.ref([]);
    function handleWsOrderUpdate() {
      if (userStore.isLoggedIn)
        fetchOrders();
    }
    common_vendor.onShow(() => {
      if (userStore.isLoggedIn)
        fetchOrders();
      utils_websocket.onWsMessage("ORDER_UPDATE", handleWsOrderUpdate);
      if (estimateTimer)
        clearInterval(estimateTimer);
      estimateTimer = setInterval(() => {
        tick.value++;
      }, 6e4);
    });
    common_vendor.onUnmounted(() => {
      utils_websocket.offWsMessage("ORDER_UPDATE", handleWsOrderUpdate);
      if (estimateTimer) {
        clearInterval(estimateTimer);
        estimateTimer = null;
      }
    });
    async function fetchOrders() {
      try {
        const res = await api_order.getMyOrders();
        orders.value = res.data || [];
      } catch (error) {
        console.error(error);
      }
    }
    function formatDateTime(dateStr) {
      if (!dateStr)
        return "";
      const date = new Date(dateStr);
      return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
    }
    function formatDuration(minutes) {
      if (minutes == null || minutes === "")
        return "-";
      const m = Number(minutes);
      if (!m || m < 0)
        return "-";
      const hours = Math.floor(m / 60);
      const mins = Math.floor(m % 60);
      return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`;
    }
    function num(v) {
      const n = Number(v);
      return Number.isFinite(n) ? n : 0;
    }
    function discountLabel(item) {
      const d = num(item.discount ?? 1);
      return d < 1 ? `${(d * 10).toFixed(1)}折` : "无折扣";
    }
    function formatMoney(v) {
      return num(v).toFixed(2);
    }
    function estimateBillableHours(item) {
      void tick.value;
      if (!item.startTime || item.status !== "in_progress")
        return 0;
      const start = new Date(item.startTime).getTime();
      const minutes = Math.max(1, Math.floor((Date.now() - start) / 6e4));
      return Math.max(1, Math.ceil(minutes / 60));
    }
    function estimateRoomFeeAfterDiscount(item) {
      var _a;
      void tick.value;
      if (item.status !== "in_progress")
        return 0;
      const rate = num((_a = item.room) == null ? void 0 : _a.hourlyRate);
      const hours = estimateBillableHours(item);
      const roomPre = rate * hours;
      return num(roomPre * num(item.discount ?? 1));
    }
    function sumGoodsAmount(item) {
      var _a;
      if (!((_a = item.items) == null ? void 0 : _a.length))
        return 0;
      return item.items.reduce((s, g) => s + num(g.amount), 0);
    }
    function roomFeePayable(item) {
      return num(item.amount) * num(item.discount ?? 1);
    }
    function estimateTotalAmount(item) {
      void tick.value;
      if (item.status === "in_progress") {
        return estimateRoomFeeAfterDiscount(item) + sumGoodsAmount(item);
      }
      return num(item.finalAmount);
    }
    function priceLabel(item) {
      if (item.status === "in_progress")
        return "预估金额";
      if (item.paymentStatus === "paid")
        return "已付金额";
      return "应付金额";
    }
    function showConsumptionCard(item) {
      if (item.status === "in_progress" || item.status === "pending_payment" || item.status === "completed") {
        return true;
      }
      return num(item.amount) > 0 || item.items && item.items.length > 0;
    }
    function displayDurationMinutes(item) {
      void tick.value;
      if (item.status === "in_progress" && item.startTime) {
        const start = new Date(item.startTime).getTime();
        return Math.max(1, Math.floor((Date.now() - start) / 6e4));
      }
      return item.duration;
    }
    function goToDetail(item) {
      common_vendor.index.navigateTo({ url: `/pages/order/detail?id=${item.id}` });
    }
    async function handleEnd(item) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要结束使用吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({ title: "结算中..." });
              const result = await api_order.endOrder(item.id);
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({ title: `费用：¥${result.data.finalAmount}`, icon: "none" });
              fetchOrders();
            } catch (error) {
              common_vendor.index.hideLoading();
              console.error(error);
            }
          }
        }
      });
    }
    function goToPay(item) {
      common_vendor.index.navigateTo({ url: `/pages/order/pay?id=${item.id}` });
    }
    function goToIndex() {
      common_vendor.index.switchTab({ url: "/pages/index/index" });
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: orders.value.length > 0
      }, orders.value.length > 0 ? {
        b: common_vendor.f(orders.value, (item, k0, i0) => {
          var _a;
          return common_vendor.e({
            a: common_vendor.n(item.status),
            b: common_vendor.t((_a = item.room) == null ? void 0 : _a.name),
            c: common_vendor.t(item.orderNo),
            d: common_vendor.t(statusMap[item.status]),
            e: common_vendor.n(item.status),
            f: common_vendor.t(formatDateTime(item.startTime)),
            g: item.endTime
          }, item.endTime ? {
            h: common_vendor.t(formatDateTime(item.endTime))
          } : {}, {
            i: item.duration || item.status === "in_progress"
          }, item.duration || item.status === "in_progress" ? {
            j: common_vendor.t(formatDuration(displayDurationMinutes(item)))
          } : {}, {
            k: showConsumptionCard(item)
          }, showConsumptionCard(item) ? common_vendor.e({
            l: common_vendor.t(item.status === "in_progress" ? "消费明细（预估）" : "消费明细"),
            m: item.status === "in_progress"
          }, item.status === "in_progress" ? {
            n: common_vendor.t(estimateBillableHours(item)),
            o: common_vendor.t(discountLabel(item)),
            p: common_vendor.t(formatMoney(estimateRoomFeeAfterDiscount(item)))
          } : item.amount > 0 ? {
            r: common_vendor.t(discountLabel(item)),
            s: common_vendor.t(formatMoney(roomFeePayable(item)))
          } : {}, {
            q: item.amount > 0,
            t: common_vendor.f(item.items, (goods, k1, i1) => {
              return {
                a: common_vendor.t(goods.productName),
                b: common_vendor.t(goods.quantity),
                c: common_vendor.t(formatMoney(goods.amount)),
                d: goods.id
              };
            })
          }) : {}, {
            v: common_vendor.t(priceLabel(item)),
            w: common_vendor.t(formatMoney(estimateTotalAmount(item))),
            x: item.status === "in_progress"
          }, item.status === "in_progress" ? {
            y: common_vendor.o(($event) => handleEnd(item), item.id)
          } : {}, {
            z: item.status === "pending_payment"
          }, item.status === "pending_payment" ? {
            A: common_vendor.o(($event) => goToPay(item), item.id)
          } : {}, {
            B: item.id,
            C: common_vendor.o(($event) => goToDetail(item), item.id)
          });
        })
      } : {
        c: common_vendor.o(goToIndex, "5f")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-80f8e5f8"]]);
wx.createPage(MiniProgramPage);
