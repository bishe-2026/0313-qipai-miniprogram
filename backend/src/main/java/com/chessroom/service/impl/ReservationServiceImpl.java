package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.ReservationDTO;
import com.chessroom.entity.Reservation;
import com.chessroom.entity.Room;
import com.chessroom.entity.User;
import com.chessroom.mapper.ReservationMapper;
import com.chessroom.mapper.RoomMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.ReservationService;
import com.chessroom.websocket.WebSocketNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WebSocketNotifyService webSocketNotifyService;

    @Override
    public Page<Reservation> getReservationList(Integer page, Integer size, Long roomId, String status,
                                                LocalDate startDate, LocalDate endDate) {
        Page<Reservation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (roomId != null) {
            wrapper.eq(Reservation::getRoomId, roomId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Reservation::getStatus, status);
        }
        if (startDate != null) {
            wrapper.ge(Reservation::getStartTime, startDate.atStartOfDay());
        }
        if (endDate != null) {
            wrapper.lt(Reservation::getStartTime, endDate.plusDays(1).atStartOfDay());
        }
        wrapper.orderByDesc(Reservation::getCreatedAt);
        
        Page<Reservation> result = reservationMapper.selectPage(pageParam, wrapper);
        
        // 填充关联信息
        for (Reservation reservation : result.getRecords()) {
            fillReservationInfo(reservation);
        }
        
        return result;
    }

    @Override
    public List<Reservation> getUserReservations(Long userId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId)
               .orderByDesc(Reservation::getCreatedAt);
        
        List<Reservation> list = reservationMapper.selectList(wrapper);
        for (Reservation reservation : list) {
            fillReservationInfo(reservation);
        }
        return list;
    }

    @Override
    public Reservation getReservationById(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation != null) {
            fillReservationInfo(reservation);
        }
        return reservation;
    }

    @Override
    public void createReservation(Long userId, ReservationDTO dto) {
        // 检查包间是否存在
        Room room = roomMapper.selectById(dto.getRoomId());
        if (room == null) {
            throw new RuntimeException("包间不存在");
        }
        
        // 检查时间段是否有冲突
        if (checkTimeConflict(dto.getRoomId(), dto.getStartTime(), dto.getEndTime(), null)) {
            throw new RuntimeException("该时间段已被预约");
        }
        
        // 检查预约时间是否合理
        if (dto.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("预约时间不能早于当前时间");
        }
        if (dto.getEndTime().isBefore(dto.getStartTime())) {
            throw new RuntimeException("结束时间不能早于开始时间");
        }
        
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setRoomId(dto.getRoomId());
        reservation.setStartTime(dto.getStartTime());
        reservation.setEndTime(dto.getEndTime());
        reservation.setStatus("pending");
        reservation.setRemark(dto.getRemark());
        
        reservationMapper.insert(reservation);
        webSocketNotifyService.notifyReservationUpdate(dto.getRoomId());
    }

    @Override
    public void updateReservationStatus(Long id, String status) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        reservation.setStatus(status);
        reservationMapper.updateById(reservation);
    }

    @Override
    public void cancelReservation(Long id, Long userId) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        // 验证是否是本人的预约（用户端）
        if (userId != null && !reservation.getUserId().equals(userId)) {
            throw new RuntimeException("无权取消他人的预约");
        }
        
        if (!"pending".equals(reservation.getStatus()) && !"confirmed".equals(reservation.getStatus())) {
            throw new RuntimeException("该预约状态无法取消");
        }
        
        reservation.setStatus("cancelled");
        reservationMapper.updateById(reservation);
        webSocketNotifyService.notifyReservationUpdate(reservation.getRoomId());
    }

    @Override
    public void confirmReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        
        if (!"pending".equals(reservation.getStatus())) {
            throw new RuntimeException("只能确认待处理的预约");
        }
        
        // 再次检查时间冲突
        if (checkTimeConflict(reservation.getRoomId(), reservation.getStartTime(), reservation.getEndTime(), id)) {
            throw new RuntimeException("该时间段已有其他确认的预约");
        }
        
        reservation.setStatus("confirmed");
        reservationMapper.updateById(reservation);
        webSocketNotifyService.notifyReservationUpdate(reservation.getRoomId());
    }

    @Override
    public boolean checkTimeConflict(Long roomId, LocalDateTime startTime, LocalDateTime endTime, Long excludeId) {
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getRoomId, roomId)
               .in(Reservation::getStatus, "pending", "confirmed")
               .and(w -> w.between(Reservation::getStartTime, startTime, endTime)
                         .or()
                         .between(Reservation::getEndTime, startTime, endTime)
                         .or()
                         .le(Reservation::getStartTime, startTime)
                         .ge(Reservation::getEndTime, endTime));
        
        if (excludeId != null) {
            wrapper.ne(Reservation::getId, excludeId);
        }
        
        return reservationMapper.selectCount(wrapper) > 0;
    }

    public List<Map<String, Object>> getBookedSlots(Long roomId, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);

        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getRoomId, roomId)
               .in(Reservation::getStatus, "pending", "confirmed")
               .lt(Reservation::getStartTime, dayEnd)
               .gt(Reservation::getEndTime, dayStart)
               .orderByAsc(Reservation::getStartTime);

        List<Reservation> reservations = reservationMapper.selectList(wrapper);
        return reservations.stream().map(r -> {
            Map<String, Object> slot = new HashMap<>();
            slot.put("startTime", r.getStartTime().toLocalTime().toString().substring(0, 5));
            slot.put("endTime", r.getEndTime().toLocalTime().toString().substring(0, 5));
            slot.put("status", r.getStatus());
            return slot;
        }).toList();
    }

    @Override
    public List<Map<String, Object>> getReservationSchedule(LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);

        // 1. 获取所有包间
        List<Room> rooms = roomMapper.selectList(null);

        // 2. 获取当天的所有有效预约（pending, confirmed）或正在使用的预约
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Reservation::getStatus, "pending", "confirmed")
               .lt(Reservation::getStartTime, dayEnd)
               .gt(Reservation::getEndTime, dayStart)
               .orderByAsc(Reservation::getStartTime);
        List<Reservation> allReservations = reservationMapper.selectList(wrapper);

        // 3. 按包间分组预约
        Map<Long, List<Reservation>> reservationMap = allReservations.stream()
                .collect(java.util.stream.Collectors.groupingBy(Reservation::getRoomId));

        // 4. 组装结果
        return rooms.stream().map(room -> {
            Map<String, Object> roomSchedule = new HashMap<>();
            roomSchedule.put("roomId", room.getId());
            roomSchedule.put("roomName", room.getName());
            
            List<Map<String, Object>> slots = java.util.Collections.emptyList();
            if (reservationMap.containsKey(room.getId())) {
                slots = reservationMap.get(room.getId()).stream().map(r -> {
                    Map<String, Object> slot = new HashMap<>();
                    slot.put("id", r.getId());
                    // 如果跨天，根据当天时间截断显示
                    LocalDateTime start = r.getStartTime().isBefore(dayStart) ? dayStart : r.getStartTime();
                    LocalDateTime end = r.getEndTime().isAfter(dayEnd) ? dayEnd : r.getEndTime();
                    slot.put("startTime", start.toLocalTime().toString().substring(0, 5));
                    slot.put("endTime", end.toLocalTime().toString().substring(0, 5));
                    slot.put("status", r.getStatus());
                    
                    // 补充用户信息方便前端展示如果需要的话
                    if (r.getUserId() != null) {
                        User user = userMapper.selectById(r.getUserId());
                        if (user != null) {
                            slot.put("userName", user.getNickname() != null ? user.getNickname() : "微信用户");
                            slot.put("userPhone", user.getPhone());
                        }
                    }
                    return slot;
                }).toList();
            }
            roomSchedule.put("slots", slots);
            return roomSchedule;
        }).toList();
    }

    private void fillReservationInfo(Reservation reservation) {
        if (reservation.getUserId() != null) {
            User user = userMapper.selectById(reservation.getUserId());
            reservation.setUser(user);
        }
        if (reservation.getRoomId() != null) {
            Room room = roomMapper.selectById(reservation.getRoomId());
            reservation.setRoom(room);
        }
    }
}
