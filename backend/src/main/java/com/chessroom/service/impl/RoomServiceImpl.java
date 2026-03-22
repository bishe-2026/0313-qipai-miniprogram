package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.RoomDTO;
import com.chessroom.entity.Order;
import com.chessroom.entity.Reservation;
import com.chessroom.entity.Room;
import com.chessroom.mapper.OrderMapper;
import com.chessroom.mapper.ReservationMapper;
import com.chessroom.mapper.RoomMapper;
import com.chessroom.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RoomServiceImpl implements RoomService {

    @Autowired
    private RoomMapper roomMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Override
    public Page<Room> getRoomList(Integer page, Integer size, String type, String status) {
        Page<Room> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Room::getType, type);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(Room::getStatus, status);
        }
        wrapper.orderByAsc(Room::getId);
        
        return roomMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public List<Room> getAllRooms() {
        LambdaQueryWrapper<Room> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Room::getId);
        return roomMapper.selectList(wrapper);
    }

    @Override
    public Room getRoomById(Long id) {
        return roomMapper.selectById(id);
    }

    @Override
    public void createRoom(RoomDTO dto) {
        Room room = new Room();
        room.setName(dto.getName());
        room.setType(dto.getType());
        room.setHourlyRate(dto.getHourlyRate());
        room.setCapacity(dto.getCapacity() != null ? dto.getCapacity() : 4);
        room.setStatus(dto.getStatus() != null ? dto.getStatus() : "available");
        room.setImage(dto.getImage());
        room.setDescription(dto.getDescription());
        roomMapper.insert(room);
    }

    @Override
    public void updateRoom(Long id, RoomDTO dto) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new RuntimeException("包间不存在");
        }
        
        if (dto.getName() != null) {
            room.setName(dto.getName());
        }
        if (dto.getType() != null) {
            room.setType(dto.getType());
        }
        if (dto.getHourlyRate() != null) {
            room.setHourlyRate(dto.getHourlyRate());
        }
        if (dto.getCapacity() != null) {
            room.setCapacity(dto.getCapacity());
        }
        if (dto.getStatus() != null) {
            room.setStatus(dto.getStatus());
        }
        if (dto.getImage() != null) {
            room.setImage(dto.getImage());
        }
        if (dto.getDescription() != null) {
            room.setDescription(dto.getDescription());
        }
        
        roomMapper.updateById(room);
    }

    @Override
    public void deleteRoom(Long id) {
        // 检查是否有进行中的订单或预约
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(Order::getRoomId, id)
                   .in(Order::getStatus, "pending", "in_progress");
        Long orderCount = orderMapper.selectCount(orderWrapper);
        
        if (orderCount > 0) {
            throw new RuntimeException("该包间有进行中的订单，无法删除");
        }
        
        LambdaQueryWrapper<Reservation> resWrapper = new LambdaQueryWrapper<>();
        resWrapper.eq(Reservation::getRoomId, id)
                  .in(Reservation::getStatus, "pending", "confirmed");
        Long resCount = reservationMapper.selectCount(resWrapper);
        
        if (resCount > 0) {
            throw new RuntimeException("该包间有未完成的预约，无法删除");
        }
        
        roomMapper.deleteById(id);
    }

    @Override
    public void updateRoomStatus(Long id, String status) {
        Room room = roomMapper.selectById(id);
        if (room == null) {
            throw new RuntimeException("包间不存在");
        }
        room.setStatus(status);
        roomMapper.updateById(room);
    }

    @Override
    public List<Room> getRoomStatus() {
        return getAllRooms();
    }
}
