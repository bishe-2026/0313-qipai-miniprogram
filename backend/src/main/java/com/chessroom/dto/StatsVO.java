package com.chessroom.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatsVO {
    // 总览数据
    private BigDecimal todayRevenue;
    private BigDecimal weekRevenue;
    private BigDecimal monthRevenue;
    private Integer todayOrders;
    private Integer totalUsers;
    private Integer totalRooms;
    
    // 收入趋势数据
    private List<Map<String, Object>> revenueTrend;
    
    // 包间使用率数据
    private List<Map<String, Object>> roomUsage;
    
    // 热门时段统计
    private List<Map<String, Object>> peakHours;
}
