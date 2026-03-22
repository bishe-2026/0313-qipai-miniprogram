"use strict";
const common_vendor = require("../../common/vendor.js");
const api_room = require("../../api/room.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "detail",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const typeMap = { mahjong: "麻将房", poker: "棋牌房", vip: "VIP包间" };
    const statusMap = { available: "空闲", in_use: "使用中", maintenance: "维护中" };
    const room = common_vendor.ref(null);
    const roomId = common_vendor.ref("");
    common_vendor.onMounted(() => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      roomId.value = currentPage.options.id;
      fetchRoomDetail();
    });
    async function fetchRoomDetail() {
      try {
        const res = await api_room.getRoomById(roomId.value);
        room.value = res.data;
      } catch (error) {
        console.error(error);
      }
    }
    function goToReserve() {
      if (!userStore.isLoggedIn) {
        common_vendor.index.showToast({ title: "请先登录", icon: "none" });
        common_vendor.index.switchTab({ url: "/pages/my/index" });
        return;
      }
      common_vendor.index.navigateTo({ url: `/pages/reservation/create?roomId=${room.value.id}` });
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: room.value
      }, room.value ? common_vendor.e({
        b: common_vendor.t(room.value.name),
        c: common_vendor.t(statusMap[room.value.status]),
        d: common_vendor.n(room.value.status),
        e: common_vendor.t(typeMap[room.value.type]),
        f: common_vendor.t(room.value.capacity),
        g: common_vendor.t(room.value.hourlyRate),
        h: room.value.description
      }, room.value.description ? {
        i: common_vendor.t(room.value.description)
      } : {}) : {}, {
        j: room.value && room.value.status === "available"
      }, room.value && room.value.status === "available" ? {
        k: common_vendor.o(goToReserve, "f3")
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-af70d973"]]);
wx.createPage(MiniProgramPage);
