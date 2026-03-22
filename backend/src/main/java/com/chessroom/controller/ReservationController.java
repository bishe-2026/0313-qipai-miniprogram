package com.chessroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.PageResult;
import com.chessroom.dto.ReservationDTO;
import com.chessroom.dto.Result;
import com.chessroom.entity.Reservation;
import com.chessroom.service.ReservationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 查询指定包间某日已预约的时间段（公开接口）
     */
    @GetMapping("/public/room/{roomId}/slots")
    public Result<List<Map<String, Object>>> getBookedSlots(
            @PathVariable Long roomId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<Map<String, Object>> slots = reservationService.getBookedSlots(roomId, date);
        return Result.success(slots);
    }

    /**
     * 查询指定日期的所有包间预约情况（管理端排期表使用）
     */
    @GetMapping("/schedule")
    public Result<List<Map<String, Object>>> getReservationSchedule(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date) {
        List<Map<String, Object>> schedule = reservationService.getReservationSchedule(date);
        return Result.success(schedule);
    }

    /**
     * 分页查询预约列表（管理端）
     */
    @GetMapping
    public Result<PageResult<Reservation>> getReservationList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<Reservation> result = reservationService.getReservationList(page, size, roomId, status, startDate, endDate);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    /**
     * 获取当前用户的预约列表
     */
    @GetMapping("/my")
    public Result<List<Reservation>> getMyReservations(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<Reservation> list = reservationService.getUserReservations(userId);
        return Result.success(list);
    }

    /**
     * 获取预约详情
     */
    @GetMapping("/{id}")
    public Result<Reservation> getReservationById(@PathVariable Long id) {
        Reservation reservation = reservationService.getReservationById(id);
        if (reservation == null) {
            return Result.error("预约不存在");
        }
        return Result.success(reservation);
    }

    /**
     * 创建预约
     */
    @PostMapping
    public Result<Void> createReservation(HttpServletRequest request, @Valid @RequestBody ReservationDTO dto) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            reservationService.createReservation(userId, dto);
            return Result.successMessage("预约成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 取消预约（用户端）
     */
    @DeleteMapping("/{id}")
    public Result<Void> cancelReservation(@PathVariable Long id, HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            reservationService.cancelReservation(id, userId);
            return Result.successMessage("取消成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 确认预约（管理端）
     */
    @PutMapping("/{id}/confirm")
    public Result<Void> confirmReservation(@PathVariable Long id) {
        try {
            reservationService.confirmReservation(id);
            return Result.successMessage("确认成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新预约状态（管理端）
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateReservationStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            reservationService.updateReservationStatus(id, status);
            return Result.successMessage("状态更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
