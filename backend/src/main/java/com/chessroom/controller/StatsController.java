package com.chessroom.controller;

import com.chessroom.dto.ReservationStatsVO;
import com.chessroom.dto.Result;
import com.chessroom.dto.StatsVO;
import com.chessroom.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    /**
     * 获取统计概览
     */
    @GetMapping("/overview")
    public Result<StatsVO> getOverview() {
        StatsVO stats = statsService.getOverview();
        return Result.success(stats);
    }

    /**
     * 获取收入趋势
     */
    @GetMapping("/revenue")
    public Result<List<Map<String, Object>>> getRevenueTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> trend = statsService.getRevenueTrend(days);
        return Result.success(trend);
    }

    /**
     * 获取包间使用率
     */
    @GetMapping("/room-usage")
    public Result<List<Map<String, Object>>> getRoomUsageStats(
            @RequestParam String startDate,
            @RequestParam String endDate) {
        List<Map<String, Object>> stats = statsService.getRoomUsageStats(startDate, endDate);
        return Result.success(stats);
    }

    /**
     * 获取热门时段
     */
    @GetMapping("/peak-hours")
    public Result<List<Map<String, Object>>> getPeakHoursStats() {
        List<Map<String, Object>> stats = statsService.getPeakHoursStats();
        return Result.success(stats);
    }

    /**
     * 预约数据汇总（复盘）
     */
    @GetMapping("/reservation-overview")
    public Result<ReservationStatsVO> getReservationOverview(
            @RequestParam(defaultValue = "7") Integer days) {
        ReservationStatsVO vo = statsService.getReservationOverview(days);
        return Result.success(vo);
    }
}
