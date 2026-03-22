"use strict";
const common_vendor = require("../../common/vendor.js");
const stores_user = require("../../stores/user.js");
const api_user = require("../../api/user.js");
const _sfc_main = {
  __name: "index",
  setup(__props) {
    const userStore = stores_user.useUserStore();
    const showRechargePopup = common_vendor.ref(false);
    const rechargeAmounts = [50, 100, 200, 500];
    const selectedAmount = common_vendor.ref(100);
    const showLoginPopup = common_vendor.ref(false);
    const loginForm = common_vendor.reactive({
      nickname: "",
      avatar: ""
    });
    function showLoginForm() {
      loginForm.nickname = "";
      loginForm.avatar = "";
      showLoginPopup.value = true;
    }
    async function handleLogin() {
      var _a, _b;
      try {
        common_vendor.index.showLoading({ title: "登录中..." });
        const deviceId = stores_user.getDeviceId();
        await userStore.login({
          code: deviceId,
          gender: 0
        });
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: "登录成功", icon: "success" });
        const nickname = (((_a = userStore.userInfo) == null ? void 0 : _a.nickname) || "").trim();
        const avatar = (((_b = userStore.userInfo) == null ? void 0 : _b.avatar) || "").trim();
        const needCompleteProfile = !nickname || nickname === "微信用户" || !avatar;
        if (needCompleteProfile) {
          loginForm.nickname = nickname && nickname !== "微信用户" ? nickname : "";
          loginForm.avatar = avatar || "";
          showLoginPopup.value = true;
        }
      } catch (error) {
        common_vendor.index.hideLoading();
        console.error(error);
        showLoginForm();
      }
    }
    function closeLoginPopup() {
      showLoginPopup.value = false;
    }
    function onChooseAvatar(e) {
      const avatarUrl = e.detail.avatarUrl;
      if (avatarUrl) {
        loginForm.avatar = avatarUrl;
      }
    }
    async function confirmLogin() {
      if (!loginForm.nickname.trim()) {
        common_vendor.index.showToast({ title: "请输入昵称", icon: "none" });
        return;
      }
      try {
        common_vendor.index.showLoading({ title: "登录中..." });
        const deviceId = stores_user.getDeviceId();
        await userStore.login({
          code: deviceId,
          nickname: loginForm.nickname.trim(),
          avatar: loginForm.avatar || "",
          gender: 0
        });
        common_vendor.index.hideLoading();
        closeLoginPopup();
        common_vendor.index.showToast({ title: "登录成功", icon: "success" });
      } catch (error) {
        common_vendor.index.hideLoading();
        console.error(error);
        common_vendor.index.showToast({ title: "登录失败", icon: "none" });
      }
    }
    function handleLogout() {
      common_vendor.index.showModal({
        title: "提示",
        content: "确定要退出登录吗？",
        success: (res) => {
          if (res.confirm) {
            userStore.logout();
            common_vendor.index.showToast({ title: "已退出", icon: "success" });
          }
        }
      });
    }
    function goToReservations() {
      common_vendor.index.switchTab({ url: "/pages/reservation/list" });
    }
    function goToOrders() {
      common_vendor.index.switchTab({ url: "/pages/order/list" });
    }
    function handleRecharge() {
      showRechargePopup.value = true;
    }
    function closeRechargePopup() {
      showRechargePopup.value = false;
    }
    async function confirmRecharge() {
      try {
        if (!selectedAmount.value) {
          common_vendor.index.showToast({ title: "请选择充值金额", icon: "none" });
          return;
        }
        common_vendor.index.showLoading({ title: "充值中..." });
        await api_user.recharge(selectedAmount.value);
        await userStore.fetchUserInfo();
        common_vendor.index.hideLoading();
        closeRechargePopup();
        common_vendor.index.showToast({ title: "充值成功", icon: "success" });
      } catch (error) {
        common_vendor.index.hideLoading();
        console.error(error);
        common_vendor.index.showToast({ title: (error == null ? void 0 : error.message) || "充值失败", icon: "none" });
      }
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: common_vendor.unref(userStore).isLoggedIn
      }, common_vendor.unref(userStore).isLoggedIn ? {
        b: common_vendor.unref(userStore).userInfo.avatar || "/static/default-avatar.png",
        c: common_vendor.t(common_vendor.unref(userStore).userInfo.nickname || "用户"),
        d: common_vendor.t(common_vendor.unref(userStore).userInfo.memberLevelName || "普通会员")
      } : {
        e: common_vendor.o(handleLogin, "0b")
      }, {
        f: common_vendor.unref(userStore).isLoggedIn
      }, common_vendor.unref(userStore).isLoggedIn ? {
        g: common_vendor.t(common_vendor.unref(userStore).userInfo.balance || "0.00"),
        h: common_vendor.t(common_vendor.unref(userStore).userInfo.points || 0),
        i: common_vendor.t((common_vendor.unref(userStore).userInfo.discount * 100).toFixed(0) || 100)
      } : {}, {
        j: common_vendor.o(goToReservations, "bc"),
        k: common_vendor.o(goToOrders, "81"),
        l: common_vendor.unref(userStore).isLoggedIn
      }, common_vendor.unref(userStore).isLoggedIn ? {
        m: common_vendor.o(handleRecharge, "4f")
      } : {}, {
        n: common_vendor.unref(userStore).isLoggedIn
      }, common_vendor.unref(userStore).isLoggedIn ? {
        o: common_vendor.o(handleLogout, "7b")
      } : {}, {
        p: showRechargePopup.value
      }, showRechargePopup.value ? {
        q: common_vendor.o(closeRechargePopup, "87"),
        r: common_vendor.f(rechargeAmounts, (amount, k0, i0) => {
          return {
            a: common_vendor.t(amount),
            b: amount,
            c: common_vendor.n(selectedAmount.value === amount ? "active" : ""),
            d: common_vendor.o(($event) => selectedAmount.value = amount, amount)
          };
        }),
        s: common_vendor.o(confirmRecharge, "90"),
        t: common_vendor.o(() => {
        }, "ed"),
        v: common_vendor.o(closeRechargePopup, "3d")
      } : {}, {
        w: showLoginPopup.value
      }, showLoginPopup.value ? {
        x: common_vendor.o(closeLoginPopup, "67"),
        y: loginForm.avatar || "/static/default-avatar.png",
        z: common_vendor.o(onChooseAvatar, "41"),
        A: loginForm.nickname,
        B: common_vendor.o(($event) => loginForm.nickname = $event.detail.value, "e8"),
        C: !loginForm.nickname.trim(),
        D: common_vendor.o(confirmLogin, "e5"),
        E: common_vendor.o(() => {
        }, "0e"),
        F: common_vendor.o(closeLoginPopup, "8b")
      } : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-276ac604"]]);
wx.createPage(MiniProgramPage);
