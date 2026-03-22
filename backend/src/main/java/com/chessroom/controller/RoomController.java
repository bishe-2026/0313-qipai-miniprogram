package com.chessroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.PageResult;
import com.chessroom.dto.Result;
import com.chessroom.dto.RoomDTO;
import com.chessroom.entity.Room;
import com.chessroom.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;

    /**
     * 分页查询包间列表
     */
    @GetMapping
    public Result<PageResult<Room>> getRoomList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status) {
        Page<Room> result = roomService.getRoomList(page, size, type, status);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    /**
     * 获取所有包间列表（用于下拉选择等）
     */
    @GetMapping("/all")
    public Result<List<Room>> getAllRooms() {
        List<Room> rooms = roomService.getAllRooms();
        return Result.success(rooms);
    }

    /**
     * 获取包间实时状态（公开接口）
     */
    @GetMapping("/public/status")
    public Result<List<Room>> getRoomStatus() {
        List<Room> rooms = roomService.getRoomStatus();
        return Result.success(rooms);
    }

    /**
     * 获取包间详情
     */
    @GetMapping("/{id}")
    public Result<Room> getRoomById(@PathVariable Long id) {
        Room room = roomService.getRoomById(id);
        if (room == null) {
            return Result.error("包间不存在");
        }
        return Result.success(room);
    }

    /**
     * 创建包间
     */
    @PostMapping
    public Result<Void> createRoom(@Valid @RequestBody RoomDTO dto) {
        try {
            roomService.createRoom(dto);
            return Result.successMessage("创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新包间信息
     */
    @PutMapping("/{id}")
    public Result<Void> updateRoom(@PathVariable Long id, @RequestBody RoomDTO dto) {
        try {
            roomService.updateRoom(id, dto);
            return Result.successMessage("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除包间
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteRoom(@PathVariable Long id) {
        try {
            roomService.deleteRoom(id);
            return Result.successMessage("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新包间状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateRoomStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            roomService.updateRoomStatus(id, status);
            return Result.successMessage("状态更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
