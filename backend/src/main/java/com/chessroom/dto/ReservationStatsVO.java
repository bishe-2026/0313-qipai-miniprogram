package com.chessroom.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class ReservationStatsVO {

    private Integer todayCount;
    private Integer weekCount;
    private Integer monthCount;
    private Long totalCount;

    /** 确认率（已确认+已完成 占 总预约） */
    private BigDecimal confirmRate;
    /** 取消率 */
    private BigDecimal cancelRate;
    /** 完成率 */
    private BigDecimal completeRate;

    private List<Map<String, Object>> reservationTrend;
    private List<Map<String, Object>> peakReservationHours;
    private List<Map<String, Object>> roomRanking;
    private List<Map<String, Object>> statusDistribution;
}
