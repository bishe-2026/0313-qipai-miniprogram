package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chessroom.dto.ReservationStatsVO;
import com.chessroom.dto.StatsVO;
import com.chessroom.entity.Order;
import com.chessroom.entity.Reservation;
import com.chessroom.entity.Room;
import com.chessroom.mapper.OrderMapper;
import com.chessroom.mapper.ReservationMapper;
import com.chessroom.mapper.RoomMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Override
    public StatsVO getOverview() {
        StatsVO stats = new StatsVO();
        
        LocalDate today = LocalDate.now();
        String todayStart = today.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String todayEnd = today.plusDays(1).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        String weekStart = today.minusDays(7).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String monthStart = today.minusDays(30).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        // 今日收入
        BigDecimal todayRevenue = orderMapper.getTotalRevenue(todayStart, todayEnd);
        stats.setTodayRevenue(todayRevenue != null ? todayRevenue : BigDecimal.ZERO);
        
        // 本周收入
        BigDecimal weekRevenue = orderMapper.getTotalRevenue(weekStart, todayEnd);
        stats.setWeekRevenue(weekRevenue != null ? weekRevenue : BigDecimal.ZERO);
        
        // 本月收入
        BigDecimal monthRevenue = orderMapper.getTotalRevenue(monthStart, todayEnd);
        stats.setMonthRevenue(monthRevenue != null ? monthRevenue : BigDecimal.ZERO);
        
        // 今日订单数
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.ge(Order::getCreatedAt, LocalDateTime.parse(todayStart, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                   .lt(Order::getCreatedAt, LocalDateTime.parse(todayEnd, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        stats.setTodayOrders(Math.toIntExact(orderMapper.selectCount(orderWrapper)));
        
        // 总用户数
        stats.setTotalUsers(Math.toIntExact(userMapper.selectCount(null)));
        
        // 总包间数
        stats.setTotalRooms(Math.toIntExact(roomMapper.selectCount(null)));
        
        // 收入趋势
        stats.setRevenueTrend(getRevenueTrend(7));
        
        // 包间使用率
        stats.setRoomUsage(getRoomUsageStats(weekStart, todayEnd));
        
        return stats;
    }

    @Override
    public List<Map<String, Object>> getRevenueTrend(Integer days) {
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String startDate = date.atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            String endDate = date.plusDays(1).atStartOfDay().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            
            BigDecimal revenue = orderMapper.getTotalRevenue(startDate, endDate);
            
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.format(DateTimeFormatter.ofPattern("MM-dd")));
            item.put("amount", revenue != null ? revenue : BigDecimal.ZERO);
            result.add(item);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getRoomUsageStats(String startDate, String endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 获取所有包间
        List<Room> rooms = roomMapper.selectList(null);
        
        // 获取订单统计
        List<Map<String, Object>> usageData = orderMapper.getRoomUsageStats(startDate, endDate);
        Map<Long, Map<String, Object>> usageMap = new HashMap<>();
        for (Map<String, Object> data : usageData) {
            Long roomId = ((Number) data.get("room_id")).longValue();
            usageMap.put(roomId, data);
        }
        
        // 计算使用率
        for (Room room : rooms) {
            Map<String, Object> item = new HashMap<>();
            item.put("roomId", room.getId());
            item.put("roomName", room.getName());
            item.put("type", room.getType());
            
            Map<String, Object> usage = usageMap.get(room.getId());
            if (usage != null) {
                Integer count = ((Number) usage.get("count")).intValue();
                Long totalDuration = usage.get("total_duration") != null ? 
                    ((Number) usage.get("total_duration")).longValue() : 0L;
                
                item.put("orderCount", count);
                item.put("totalDuration", totalDuration);
                
                // 计算使用率（假设每天工作12小时）
                long availableMinutes = 7 * 12 * 60; // 一周可用分钟数
                BigDecimal usageRate = BigDecimal.valueOf(totalDuration)
                    .divide(BigDecimal.valueOf(availableMinutes), 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
                item.put("usageRate", usageRate.setScale(1, RoundingMode.HALF_UP));
            } else {
                item.put("orderCount", 0);
                item.put("totalDuration", 0);
                item.put("usageRate", BigDecimal.ZERO);
            }
            
            result.add(item);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getPeakHoursStats() {
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 简化实现：返回固定的热门时段数据
        String[] hours = {"08:00", "10:00", "12:00", "14:00", "16:00", "18:00", "20:00", "22:00"};
        int[] counts = {5, 12, 18, 25, 30, 35, 28, 15};
        
        for (int i = 0; i < hours.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("hour", hours[i]);
            item.put("count", counts[i]);
            result.add(item);
        }
        
        return result;
    }

    @Override
    public ReservationStatsVO getReservationOverview(Integer trendDays) {
        ReservationStatsVO vo = new ReservationStatsVO();
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.plusDays(1).atStartOfDay();

        LambdaQueryWrapper<Reservation> w = new LambdaQueryWrapper<>();
        w.ge(Reservation::getStartTime, todayStart).lt(Reservation::getStartTime, todayEnd);
        vo.setTodayCount(Math.toIntExact(reservationMapper.selectCount(w)));

        LocalDateTime weekStart = today.minusDays(6).atStartOfDay();
        w = new LambdaQueryWrapper<>();
        w.ge(Reservation::getStartTime, weekStart).lt(Reservation::getStartTime, todayEnd);
        vo.setWeekCount(Math.toIntExact(reservationMapper.selectCount(w)));

        LocalDateTime monthStart = today.minusDays(29).atStartOfDay();
        w = new LambdaQueryWrapper<>();
        w.ge(Reservation::getStartTime, monthStart).lt(Reservation::getStartTime, todayEnd);
        vo.setMonthCount(Math.toIntExact(reservationMapper.selectCount(w)));

        long total = reservationMapper.selectCount(null);
        vo.setTotalCount(total);

        List<Reservation> allForRate = reservationMapper.selectList(null);
        long confirmed = 0, completed = 0, cancelled = 0;
        for (Reservation r : allForRate) {
            String s = r.getStatus();
            if ("confirmed".equals(s)) {
                confirmed++;
            } else if ("completed".equals(s)) {
                completed++;
            } else if ("cancelled".equals(s)) {
                cancelled++;
            }
        }
        if (total > 0) {
            // 确认率：已进入确认或完成态的占比（待确认视为未确认）
            long confirmedOrDone = confirmed + completed;
            vo.setConfirmRate(pct(confirmedOrDone, total));
            vo.setCancelRate(pct(cancelled, total));
            vo.setCompleteRate(pct(completed, total));
        } else {
            vo.setConfirmRate(BigDecimal.ZERO);
            vo.setCancelRate(BigDecimal.ZERO);
            vo.setCompleteRate(BigDecimal.ZERO);
        }

        int days = trendDays != null && trendDays > 0 && trendDays <= 90 ? trendDays : 7;
        List<Map<String, Object>> trend = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            LocalDateTime ds = d.atStartOfDay();
            LocalDateTime de = d.plusDays(1).atStartOfDay();
            LambdaQueryWrapper<Reservation> tw = new LambdaQueryWrapper<>();
            tw.ge(Reservation::getCreatedAt, ds).lt(Reservation::getCreatedAt, de);
            long c = reservationMapper.selectCount(tw);
            Map<String, Object> row = new HashMap<>();
            row.put("date", d.format(DateTimeFormatter.ofPattern("MM-dd")));
            row.put("count", c);
            trend.add(row);
        }
        vo.setReservationTrend(trend);

        LocalDateTime statFrom = today.minusDays(30).atStartOfDay();
        List<Reservation> recentForHour = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>().ge(Reservation::getStartTime, statFrom));
        int[] hourCounts = new int[24];
        for (Reservation r : recentForHour) {
            if (r.getStartTime() != null) {
                hourCounts[r.getStartTime().getHour()]++;
            }
        }
        List<Map<String, Object>> peakHours = new ArrayList<>();
        for (int h = 0; h < 24; h++) {
            Map<String, Object> row = new HashMap<>();
            row.put("hour", String.format("%02d:00", h));
            row.put("count", hourCounts[h]);
            peakHours.add(row);
        }
        vo.setPeakReservationHours(peakHours);

        Map<Long, Long> roomCounts = new HashMap<>();
        for (Reservation r : recentForHour) {
            if (r.getRoomId() != null) {
                roomCounts.merge(r.getRoomId(), 1L, Long::sum);
            }
        }
        List<Room> rooms = roomMapper.selectList(null);
        List<Map<String, Object>> ranking = new ArrayList<>();
        for (Room room : rooms) {
            Map<String, Object> row = new HashMap<>();
            row.put("roomId", room.getId());
            row.put("roomName", room.getName());
            row.put("count", roomCounts.getOrDefault(room.getId(), 0L));
            ranking.add(row);
        }
        ranking.sort((a, b) -> Long.compare(
                ((Number) b.get("count")).longValue(),
                ((Number) a.get("count")).longValue()));
        vo.setRoomRanking(ranking);

        List<Reservation> recentForStatus = reservationMapper.selectList(
                new LambdaQueryWrapper<Reservation>().ge(Reservation::getCreatedAt, statFrom));
        Map<String, Long> statusCount = new HashMap<>();
        for (Reservation r : recentForStatus) {
            String st = r.getStatus() != null ? r.getStatus() : "unknown";
            statusCount.merge(st, 1L, Long::sum);
        }
        List<Map<String, Object>> statusList = new ArrayList<>();
        for (Map.Entry<String, Long> e : statusCount.entrySet()) {
            Map<String, Object> row = new HashMap<>();
            row.put("status", e.getKey());
            row.put("count", e.getValue());
            statusList.add(row);
        }
        vo.setStatusDistribution(statusList);

        return vo;
    }

    private static BigDecimal pct(long part, long total) {
        return BigDecimal.valueOf(part)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 1, RoundingMode.HALF_UP);
    }
}
