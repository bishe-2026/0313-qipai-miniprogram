"use strict";
const common_vendor = require("../../common/vendor.js");
const api_room = require("../../api/room.js");
const api_reservation = require("../../api/reservation.js");
const OPEN_HOUR = 10;
const CLOSE_HOUR = 24;
const _sfc_main = {
  __name: "create",
  setup(__props) {
    const typeMap = { mahjong: "麻将房", poker: "棋牌房", vip: "VIP包间" };
    const room = common_vendor.ref(null);
    const roomId = common_vendor.ref("");
    const slotsLoading = common_vendor.ref(false);
    const bookedSlots = common_vendor.ref([]);
    const selectedHours = common_vendor.ref([]);
    const anchorHour = common_vendor.ref(null);
    const form = common_vendor.reactive({
      date: "",
      startTime: "",
      endTime: "",
      remark: ""
    });
    const minDate = (/* @__PURE__ */ new Date()).toISOString().split("T")[0];
    const timeSlots = common_vendor.computed(() => {
      const slots = [];
      for (let h = OPEN_HOUR; h < CLOSE_HOUR; h++) {
        const label = `${String(h).padStart(2, "0")}:00`;
        const nextLabel = `${String(h + 1).padStart(2, "0")}:00`;
        let state = getSlotBaseState(h);
        if (state === "available" && selectedHours.value.includes(h)) {
          state = "selected";
        }
        slots.push({ hour: h, label, nextLabel, state });
      }
      return slots;
    });
    const hasConflict = common_vendor.computed(() => {
      if (!form.startTime || !form.endTime)
        return false;
      const selStart = parseTimeToMinutes(form.startTime);
      const selEnd = parseTimeToMinutes(form.endTime);
      if (selEnd <= selStart)
        return false;
      for (const booked of bookedSlots.value) {
        const bStart = parseTimeToMinutes(booked.startTime);
        const bEnd = parseTimeToMinutes(booked.endTime);
        if (selStart < bEnd && selEnd > bStart)
          return true;
      }
      return false;
    });
    const duration = common_vendor.computed(() => {
      if (!form.startTime || !form.endTime)
        return 0;
      const start = form.startTime.split(":").map(Number);
      const end = form.endTime.split(":").map(Number);
      const startMinutes = start[0] * 60 + start[1];
      const endMinutes = end[0] * 60 + end[1];
      if (endMinutes <= startMinutes)
        return 0;
      return Math.ceil((endMinutes - startMinutes) / 60);
    });
    const estimatedPrice = common_vendor.computed(() => {
      if (!room.value || duration.value <= 0)
        return 0;
      return (room.value.hourlyRate * duration.value).toFixed(2);
    });
    const canSubmit = common_vendor.computed(() => {
      return form.date && form.startTime && form.endTime && duration.value > 0 && !hasConflict.value;
    });
    const selectionStepText = common_vendor.computed(() => {
      if (!form.date)
        return "";
      if (anchorHour.value === null)
        return "请在上方先选择开始时段，再选择结束时段";
      if (selectedHours.value.length <= 1)
        return "已选开始时段，请继续选择结束时段";
      return "已完成连续多选，点击已选区间可重选";
    });
    common_vendor.onMounted(() => {
      const pages = getCurrentPages();
      const currentPage = pages[pages.length - 1];
      roomId.value = currentPage.options.roomId;
      fetchRoomDetail();
    });
    common_vendor.watch(() => form.date, (newDate) => {
      if (newDate) {
        fetchBookedSlots();
      }
    });
    function parseTimeToMinutes(timeStr) {
      const parts = timeStr.split(":").map(Number);
      return parts[0] * 60 + parts[1];
    }
    function getSlotBaseState(hour) {
      const slotStart = hour * 60;
      const slotEnd = (hour + 1) * 60;
      for (const booked of bookedSlots.value) {
        const bStart = parseTimeToMinutes(booked.startTime);
        const bEnd = parseTimeToMinutes(booked.endTime);
        if (slotStart < bEnd && slotEnd > bStart) {
          return "booked";
        }
      }
      if (form.date === minDate) {
        const now = /* @__PURE__ */ new Date();
        const currentMinutes = now.getHours() * 60 + now.getMinutes();
        if (slotEnd <= currentMinutes) {
          return "past";
        }
      }
      return "available";
    }
    function buildHourRange(startHour, endHour) {
      const hours = [];
      for (let h = startHour; h <= endHour; h++) {
        hours.push(h);
      }
      return hours;
    }
    function syncSelectedRange(hours) {
      if (!hours.length) {
        clearSelection();
        return;
      }
      const sortedHours = [...hours].sort((a, b) => a - b);
      selectedHours.value = sortedHours;
      anchorHour.value = sortedHours[0];
      form.startTime = minutesToTime(sortedHours[0] * 60);
      form.endTime = minutesToTime((sortedHours[sortedHours.length - 1] + 1) * 60);
    }
    function clearSelection() {
      selectedHours.value = [];
      anchorHour.value = null;
      form.startTime = "";
      form.endTime = "";
    }
    async function fetchRoomDetail() {
      try {
        const res = await api_room.getRoomById(roomId.value);
        room.value = res.data;
      } catch (error) {
        console.error(error);
      }
    }
    async function fetchBookedSlots() {
      slotsLoading.value = true;
      try {
        const res = await api_reservation.getBookedSlots(roomId.value, form.date);
        bookedSlots.value = res.data || [];
      } catch (error) {
        console.error(error);
        bookedSlots.value = [];
      } finally {
        slotsLoading.value = false;
      }
    }
    function minutesToTime(minutes) {
      const h = Math.floor(minutes / 60);
      const m = minutes % 60;
      return `${String(h).padStart(2, "0")}:${String(m).padStart(2, "0")}`;
    }
    function hasUnavailableHour(startHour, endHour) {
      for (let h = startHour; h <= endHour; h++) {
        const state = getSlotBaseState(h);
        if (state === "booked" || state === "past") {
          return true;
        }
      }
      return false;
    }
    function onSlotClick(slot) {
      if (slot.state === "booked" || slot.state === "past")
        return;
      if (slot.state === "selected") {
        clearSelection();
        return;
      }
      if (!selectedHours.value.length) {
        anchorHour.value = slot.hour;
        syncSelectedRange([slot.hour]);
        return;
      }
      const startHour = Math.min(anchorHour.value, slot.hour);
      const endHour = Math.max(anchorHour.value, slot.hour);
      if (hasUnavailableHour(startHour, endHour)) {
        common_vendor.index.showToast({ title: "所选区间包含不可用时段，请重新选择", icon: "none" });
        return;
      }
      syncSelectedRange(buildHourRange(startHour, endHour));
    }
    function onDateChange(e) {
      form.date = e.detail.value;
      clearSelection();
    }
    function buildReservationDateTime(dateStr, timeStr) {
      if (timeStr === "24:00") {
        const nextDay = /* @__PURE__ */ new Date(`${dateStr}T00:00:00`);
        nextDay.setDate(nextDay.getDate() + 1);
        const year = nextDay.getFullYear();
        const month = String(nextDay.getMonth() + 1).padStart(2, "0");
        const day = String(nextDay.getDate()).padStart(2, "0");
        return `${year}-${month}-${day}T00:00:00`;
      }
      return `${dateStr}T${timeStr}:00`;
    }
    async function handleSubmit() {
      if (!canSubmit.value)
        return;
      try {
        common_vendor.index.showLoading({ title: "提交中..." });
        const startTime = buildReservationDateTime(form.date, form.startTime);
        const endTime = buildReservationDateTime(form.date, form.endTime);
        await api_reservation.createReservation({
          roomId: roomId.value,
          startTime,
          endTime,
          remark: form.remark
        });
        common_vendor.index.hideLoading();
        common_vendor.index.showToast({ title: "预约成功", icon: "success" });
        setTimeout(() => {
          common_vendor.index.switchTab({ url: "/pages/reservation/list" });
        }, 1500);
      } catch (error) {
        common_vendor.index.hideLoading();
        console.error(error);
      }
    }
    return (_ctx, _cache) => {
      return common_vendor.e({
        a: room.value
      }, room.value ? {
        b: common_vendor.t(room.value.name),
        c: common_vendor.t(room.value.hourlyRate),
        d: common_vendor.t(typeMap[room.value.type]),
        e: common_vendor.t(room.value.capacity)
      } : {}, {
        f: common_vendor.t(form.date || "请选择日期"),
        g: form.date,
        h: common_vendor.unref(minDate),
        i: common_vendor.o(onDateChange, "f0"),
        j: form.date
      }, form.date ? common_vendor.e({
        k: !slotsLoading.value
      }, !slotsLoading.value ? {
        l: common_vendor.f(timeSlots.value, (slot, k0, i0) => {
          return {
            a: common_vendor.t(slot.label),
            b: slot.hour,
            c: common_vendor.n(slot.state),
            d: common_vendor.o(($event) => onSlotClick(slot), slot.hour)
          };
        })
      } : {}) : {}, {
        m: form.startTime
      }, form.startTime ? {
        n: common_vendor.t(form.startTime)
      } : {}, {
        o: !form.startTime ? 1 : "",
        p: selectionStepText.value
      }, selectionStepText.value ? {
        q: common_vendor.t(selectionStepText.value)
      } : {}, {
        r: form.endTime
      }, form.endTime ? {
        s: common_vendor.t(form.endTime)
      } : {}, {
        t: !form.endTime ? 1 : "",
        v: duration.value > 0
      }, duration.value > 0 ? {
        w: common_vendor.t(duration.value)
      } : {}, {
        x: hasConflict.value
      }, hasConflict.value ? {} : {}, {
        y: form.remark,
        z: common_vendor.o(($event) => form.remark = $event.detail.value, "9a"),
        A: duration.value > 0
      }, duration.value > 0 ? {
        B: common_vendor.t(duration.value),
        C: common_vendor.t(estimatedPrice.value)
      } : {}, {
        D: !canSubmit.value ? 1 : "",
        E: common_vendor.o(handleSubmit, "57")
      });
    };
  }
};
const MiniProgramPage = /* @__PURE__ */ common_vendor._export_sfc(_sfc_main, [["__scopeId", "data-v-d035273a"]]);
wx.createPage(MiniProgramPage);
