package com.chessroom.service;

import com.chessroom.dto.ReservationStatsVO;
import com.chessroom.dto.StatsVO;

import java.util.List;
import java.util.Map;

public interface StatsService {

    /**
     * 获取统计概览数据
     */
    StatsVO getOverview();

    /**
     * 获取收入趋势（最近N天）
     */
    List<Map<String, Object>> getRevenueTrend(Integer days);

    /**
     * 获取包间使用率统计
     */
    List<Map<String, Object>> getRoomUsageStats(String startDate, String endDate);

    /**
     * 获取热门时段统计
     */
    List<Map<String, Object>> getPeakHoursStats();

    /**
     * 预约数据汇总（管理端复盘）
     */
    ReservationStatsVO getReservationOverview(Integer trendDays);
}
