"use strict";
const common_vendor = require("../../common/vendor.js");
const api_order = require("../../api/order.js");
const stores_user = require("../../stores/user.js");
const _sfc_main = {
  __name: "pay",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const order = common_vendor.ref(null);
    const orderId = common_vendor.ref("");
    const selectedMethod = common_vendor.ref("wechat");
    const paymentMethods = [
      { value: "wechat", label: "微信支付", icon: "💳" },
      { value: "alipay", label: "支付宝", icon: "💰" },
      { value: "balance", label: `余额支付`, icon: "🏦" },
      { value: "cash", label: "现金支付", icon: "💵" }
    ];
    common_vendor.onMounted(() => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      orderId.value = currentPage.options.id;
      fetchOrderDetail();
    });
    async function fetchOrderDetail() {
      try {
        const res = await api_order.getOrderById(orderId.value);
        order.value = res.data;
      } catch (error) {
        console.error(error);
      }
    }
    function formatDuration(minutes) {
      if (!minutes)
        return "-";
      const hours = Math.floor(minutes / 60);
      const mins = minutes % 60;
      return hours > 0 ? `${hours}小时${mins}分钟` : `${mins}分钟`;
    }
    async function handlePay() {
      common_vendor.index.showModal({
        title: "模拟支付",
        content: `确认使用${getMethodLabel(selectedMethod.value)}支付 ¥${order.value.finalAmount}？`,
        success: async (res) => {
          if (res.confirm) {
            try {
              common_vendor.index.showLoading({ title: "支付中..." });
              await api_order.payOrder(orderId.value, {
                paymentMethod: selectedMethod.value
              });
              common_vendor.index.hideLoading();
              if (selectedMethod.value === "balance") {
                userStore.fetchUserInfo();
              }
              common_vendor.index.showToast({ title: "支付成功", icon: "success" });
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
    function getMethodLabel(value) {
      const method = paymentMethods.find((m) => m.value === value);
      return method ? method.label : value;
    }
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: order.value
      }, order.value ? {
        b: common_vendor.t(order.value.finalAmount),
        c: common_vendor.t(order.value.orderNo),
        d: common_vendor.t((_a = order.value.room) == null ? void 0 : _a.name),
        e: common_vendor.t(formatDuration(order.value.duration)),
        f: common_vendor.f(paymentMethods, (method, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(method.icon),
            b: common_vendor.t(method.label),
            c: selectedMethod.value === method.value
          }, selectedMethod.value === method.value ? {} : {}, {
            d: method.value,
            e: common_vendor.n(selectedMethod.value === method.value ? "active" : ""),
            f: common_vendor.o(($event) => selectedMethod.value = method.value, method.value)
          });
        }),
        g: common_vendor.o(handlePay, "61")
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-faef4742"]]);
wx.createPage(MiniProgramPage);
