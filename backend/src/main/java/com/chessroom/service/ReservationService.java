package com.chessroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.ReservationDTO;
import com.chessroom.entity.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface ReservationService {

    /**
     * 分页查询预约列表（管理端）
     */
    Page<Reservation> getReservationList(Integer page, Integer size, Long roomId, String status,
                                         LocalDate startDate, LocalDate endDate);

    /**
     * 获取用户的预约列表
     */
    List<Reservation> getUserReservations(Long userId);

    /**
     * 获取预约详情
     */
    Reservation getReservationById(Long id);

    /**
     * 创建预约
     */
    void createReservation(Long userId, ReservationDTO dto);

    /**
     * 更新预约状态
     */
    void updateReservationStatus(Long id, String status);

    /**
     * 取消预约
     */
    void cancelReservation(Long id, Long userId);

    /**
     * 确认预约（管理端）
     */
    void confirmReservation(Long id);

    /**
     * 检查时间段是否有冲突
     */
    boolean checkTimeConflict(Long roomId, java.time.LocalDateTime startTime, java.time.LocalDateTime endTime, Long excludeId);

    /**
     * 查询指定包间某日已预约的时间段
     */
    /**
     * 查询指定日期的所有包间预约情况
     */
    List<java.util.Map<String, Object>> getReservationSchedule(java.time.LocalDate date);
    /**
     * 查询指定包间的预约情况（公开接口）
     */
    List<java.util.Map<String, Object>> getBookedSlots(Long roomId, java.time.LocalDate date);
}
