package com.chessroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chessroom.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("SELECT DATE(created_at) as date, SUM(final_amount) as amount " +
            "FROM orders WHERE payment_status = 'paid' " +
            "AND created_at >= #{startDate} AND created_at <= #{endDate} " +
            "GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> getRevenueByDateRange(@Param("startDate") String startDate, 
                                                      @Param("endDate") String endDate);

    @Select("SELECT SUM(final_amount) FROM orders WHERE payment_status = 'paid' " +
            "AND created_at >= #{startDate} AND created_at <= #{endDate}")
    BigDecimal getTotalRevenue(@Param("startDate") String startDate, 
                                @Param("endDate") String endDate);

    @Select("SELECT room_id, COUNT(*) as count, SUM(duration) as total_duration " +
            "FROM orders WHERE status = 'completed' " +
            "AND created_at >= #{startDate} AND created_at <= #{endDate} " +
            "GROUP BY room_id")
    List<Map<String, Object>> getRoomUsageStats(@Param("startDate") String startDate, 
                                                  @Param("endDate") String endDate);
}
