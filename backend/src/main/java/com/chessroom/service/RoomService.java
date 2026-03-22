package com.chessroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.RoomDTO;
import com.chessroom.entity.Room;

import java.util.List;

public interface RoomService {

    /**
     * 分页查询包间列表
     */
    Page<Room> getRoomList(Integer page, Integer size, String type, String status);

    /**
     * 获取所有包间列表
     */
    List<Room> getAllRooms();

    /**
     * 获取包间详情
     */
    Room getRoomById(Long id);

    /**
     * 创建包间
     */
    void createRoom(RoomDTO dto);

    /**
     * 更新包间信息
     */
    void updateRoom(Long id, RoomDTO dto);

    /**
     * 删除包间
     */
    void deleteRoom(Long id);

    /**
     * 更新包间状态
     */
    void updateRoomStatus(Long id, String status);

    /**
     * 获取包间实时状态
     */
    List<Room> getRoomStatus();
}
