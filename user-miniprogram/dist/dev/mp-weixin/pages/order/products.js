"use strict";
const common_vendor = require("../../common/vendor.js");
const api_product = require("../../api/product.js");
const api_order = require("../../api/order.js");
const _sfc_main = {
  __name: "products",
  setup(__props) {
    const order = common_vendor.ref(null);
    const orderId = common_vendor.ref("");
    const products = common_vendor.ref([]);
    const keyword = common_vendor.ref("");
    const quantities = common_vendor.ref({});
    const selectedCountMap = common_vendor.computed(() => {
      var _a;
      const map = {};
      (((_a = order.value) == null ? void 0 : _a.items) || []).forEach((item) => {
        map[item.productId] = item.quantity;
      });
      return map;
    });
    const filteredProducts = common_vendor.computed(() => {
      const text = keyword.value.trim().toLowerCase();
      if (!text)
        return products.value;
      return products.value.filter(
        (item) => {
          var _a, _b;
          return ((_a = item.name) == null ? void 0 : _a.toLowerCase().includes(text)) || ((_b = item.category) == null ? void 0 : _b.toLowerCase().includes(text));
        }
      );
    });
    common_vendor.onMounted(() => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      orderId.value = currentPage.options.id;
      fetchPageData();
    });
    common_vendor.onShow(() => {
      if (orderId.value) {
        fetchPageData();
      }
    });
    async function fetchPageData() {
      await Promise.all([fetchOrderDetail(), fetchProducts()]);
    }
    async function fetchOrderDetail() {
      var _a;
      try {
        const res = ((_a = order.value) == null ? void 0 : _a.status) === "in_progress" ? await api_order.calculateOrderAmount(orderId.value) : await api_order.getOrderById(orderId.value);
        order.value = res.data;
      } catch (error) {
        console.error(error);
      }
    }
    async function fetchProducts() {
      try {
        const res = await api_product.getPublicProducts();
        products.value = res.data || [];
        const nextQuantities = {};
        products.value.forEach((item) => {
          nextQuantities[item.id] = quantities.value[item.id] || 1;
        });
        quantities.value = nextQuantities;
      } catch (error) {
        console.error(error);
      }
    }
    async function handleAdd(product) {
      if (!order.value || !["in_progress", "pending_payment"].includes(order.value.status)) {
        common_vendor.index.showToast({ title: "当前订单不可添加商品", icon: "none" });
        return;
      }
      const quantity = Number(quantities.value[product.id] || 1);
      if (!quantity || quantity < 1) {
        common_vendor.index.showToast({ title: "请输入正确数量", icon: "none" });
        return;
      }
      try {
        common_vendor.index.showLoading({ title: "添加中..." });
        const res = await api_order.addOrderItem(orderId.value, {
          productId: product.id,
          quantity
        });
        order.value = res.data;
        quantities.value[product.id] = 1;
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: "已加入订单", icon: "success" });
        fetchProducts();
      } catch (error) {
        common_vendor.index.hideLoading();
        console.error(error);
      }
    }
    function formatAmount(value) {
      return Number(value || 0).toFixed(2);
    }
    return (_ctx, _cache) => {
      var _a;
      return common_vendor.e({
        a: order.value
      }, order.value ? common_vendor.e({
        b: common_vendor.t(order.value.orderNo),
        c: common_vendor.t((_a = order.value.room) == null ? void 0 : _a.name),
        d: common_vendor.t(formatAmount(order.value.amount)),
        e: common_vendor.t(formatAmount(order.value.goodsAmount)),
        f: common_vendor.t(formatAmount(order.value.finalAmount)),
        g: keyword.value,
        h: common_vendor.o(($event) => keyword.value = $event.detail.value, "83"),
        i: filteredProducts.value.length > 0
      }, filteredProducts.value.length > 0 ? {
        j: common_vendor.f(filteredProducts.value, (product, k0, i0) => {
          return common_vendor.e({
            a: common_vendor.t(product.name),
            b: common_vendor.t(product.category || "未分类"),
            c: product.description
          }, product.description ? {
            d: common_vendor.t(product.description)
          } : {}, {
            e: common_vendor.t(formatAmount(product.price)),
            f: common_vendor.t(product.stock),
            g: selectedCountMap.value[product.id]
          }, selectedCountMap.value[product.id] ? {
            h: common_vendor.t(selectedCountMap.value[product.id])
          } : {}, {
            i: quantities.value[product.id],
            j: common_vendor.o(($event) => quantities.value[product.id] = $event.detail.value, product.id),
            k: common_vendor.t(product.stock > 0 ? "加入订单" : "已售罄"),
            l: product.stock <= 0 ? 1 : "",
            m: product.stock <= 0,
            n: common_vendor.o(($event) => handleAdd(product), product.id),
            o: product.id
          });
        })
      } : {}) : {});
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-e4a33a55"]]);
wx.createPage(MiniProgramPage);
