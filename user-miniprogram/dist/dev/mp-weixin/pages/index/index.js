"use strict";
const common_vendor = require("../../common/vendor.js");
const api_room = require("../../api/room.js");
const api_order = require("../../api/order.js");
const stores_user = require("../../stores/user.js");
const utils_websocket = require("../../utils/websocket.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const typeMap = { mahjong: "麻将房", poker: "棋牌房", vip: "VIP包间" };
    const statusMap = { available: "空闲", in_use: "使用中", maintenance: "维护中" };
    const roomList = common_vendor.ref([]);
    function handleWsRoomUpdate() {
      fetchRooms();
    }
    common_vendor.onMounted(() => {
      fetchRooms();
      utils_websocket.onWsMessage("ROOM_STATUS_CHANGE", handleWsRoomUpdate);
    });
    common_vendor.onUnmounted(() => {
      utils_websocket.offWsMessage("ROOM_STATUS_CHANGE", handleWsRoomUpdate);
    });
    async function fetchRooms() {
      try {
        const res = await api_room.getRoomStatus();
        roomList.value = res.data || [];
      } catch (error) {
        console.error(error);
      }
    }
    function refreshRooms() {
      fetchRooms();
      common_vendor.index.showToast({ title: "已刷新", icon: "success" });
    }
    function goToRoomDetail(room) {
      common_vendor.index.navigateTo({ url: `/pages/room/detail?id=${room.id}` });
    }
    function goToReserve(room) {
      if (!userStore.isLoggedIn) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        common_vendor.index.switchTab({ url: "/pages/my/index" });
        return;
      }
      common_vendor.index.navigateTo({ url: `/pages/reservation/create?roomId=${room.id}` });
    }
    function goToReservation() {
      common_vendor.index.switchTab({ url: "/pages/reservation/list" });
    }
    function goToOrders() {
      common_vendor.index.switchTab({ url: "/pages/order/list" });
    }
    async function goToProducts() {
      if (!userStore.isLoggedIn) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        common_vendor.index.switchTab({ url: "/pages/my/index" });
        return;
      }
      try {
        const res = await api_order.getMyOrders();
        const orders = res.data || [];
        const targetOrder = orders.find((item) => item.status === "in_progress") || orders.find((item) => item.status === "pending_payment");
        if (!targetOrder) {
          common_vendor.index.showToast({ title: "请先开台后再购买商品", icon: "none" });
          return;
        }
        common_vendor.index.navigateTo({ url: `/pages/order/products?id=${targetOrder.id}` });
      } catch (error) {
        console.error(error);
      }
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.o(goToReservation, "9a"),
        b: common_vendor.o(goToOrders, "db"),
        c: common_vendor.o(goToProducts, "95"),
        d: common_vendor.o(refreshRooms, "48"),
        e: roomList.value.length > 0
      }, roomList.value.length > 0 ? {
        f: common_vendor.f(roomList.value, (room, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.n(room.status),
            b: common_vendor.t(room.name),
            c: common_vendor.t(typeMap[room.type]),
            d: common_vendor.t(statusMap[room.status]),
            e: common_vendor.n(room.status),
            f: common_vendor.t(room.capacity),
            g: common_vendor.t(room.hourlyRate),
            h: room.status === "available"
          }, room.status === "available" ? {
            i: common_vendor.o(($event) => goToReserve(room), room.id)
          } : {}, {
            j: room.id,
            k: common_vendor.o(($event) => goToRoomDetail(room), room.id)
          });
        })
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-83a5a03c"]]);
wx.createPage(MiniProgramPage);
