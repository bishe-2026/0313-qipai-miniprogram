"use strict";
const common_vendor = require("../../common/vendor.js");
const api_reservation = require("../../api/reservation.js");
const api_order = require("../../api/order.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "list",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const statusMap = {
      pending: "待确认",
      confirmed: "已确认",
      completed: "已完成",
      cancelled: "已取消"
    };
    const reservations = common_vendor.ref([]);
    common_vendor.onShow(() => {
      if (userStore.isLoggedIn)
        fetchReservations();
    });
    async function fetchReservations() {
      try {
        const res = await api_reservation.getMyReservations();
        reservations.value = res.data || [];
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
    function handleCancel(item) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要取消该预约吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              await api_reservation.cancelReservation(item.id);
              common_vendor.index.showToast({ title: "已取消", icon: "success" });
              fetchReservations();
            } catch (error) {
              console.error(error);
            }
          }
        }
      });
    }
    async function handleStartOrder(item) {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要开始使用该包间吗？",
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({ title: "开台中..." });
              await api_order.createOrder({
                roomId: item.roomId,
                reservationId: item.id
              });
              common_vendor.index.hideLoading();
              common_vendor.index.showToast({ title: "开台成功", icon: "success" });
              setTimeout(() => {
                common_vendor.index.switchTab({ url: "/pages/order/list" });
              }, 1500);
            } catch (error) {
              common_vendor.index.hideLoading();
              console.error(error);
            }
          }
        }
      });
    }
    function goToIndex() {
      common_vendor.index.switchTab({ url: "/pages/index/index" });
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: reservations.value.length > 0
      }, reservations.value.length > 0 ? {
        b: common_vendor.f(reservations.value, (item, k0, i0) => {
          var _a;
          return common_vendor.e({
            a: common_vendor.n(item.status),
            b: common_vendor.t((_a = item.room) == null ? void 0 : _a.name),
            c: common_vendor.t(statusMap[item.status]),
            d: common_vendor.n(item.status),
            e: common_vendor.t(formatDateTime(item.startTime)),
            f: common_vendor.t(formatDateTime(item.endTime)),
            g: item.remark
          }, item.remark ? {
            h: common_vendor.t(item.remark)
          } : {}, {
            i: ["pending", "confirmed"].includes(item.status)
          }, ["pending", "confirmed"].includes(item.status) ? common_vendor.e({
            j: common_vendor.o(($event) => handleCancel(item), item.id),
            k: item.status === "confirmed"
          }, item.status === "confirmed" ? {
            l: common_vendor.o(($event) => handleStartOrder(item), item.id)
          } : {}) : {}, {
            m: item.id
          });
        })
      } : {
        c: common_vendor.o(goToIndex, "13")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-e6c51e60"]]);
wx.createPage(MiniProgramPage);
