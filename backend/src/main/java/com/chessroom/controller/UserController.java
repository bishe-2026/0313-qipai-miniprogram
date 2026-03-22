package com.chessroom.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.PageResult;
import com.chessroom.dto.Result;
import com.chessroom.dto.UserDTO;
import com.chessroom.entity.User;
import com.chessroom.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表（管理端）
     */
    @GetMapping
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword) {
        Page<User> result = userService.getUserList(page, size, keyword);
        return Result.success(PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize()));
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 更新用户信息（管理端）
     */
    @PutMapping("/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody UserDTO dto) {
        try {
            userService.updateUser(id, dto);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息（小程序端）
     */
    @GetMapping("/profile")
    public Result<User> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        User user = userService.getUserById(userId);
        return Result.success(user);
    }

    /**
     * 更新当前用户信息（小程序端）
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(HttpServletRequest request, @RequestBody UserDTO dto) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            userService.updateProfile(userId, dto);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户充值（模拟）
     */
    @PostMapping("/recharge")
    public Result<Void> recharge(HttpServletRequest request, @RequestParam BigDecimal amount) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            userService.recharge(userId, amount);
            return Result.successMessage("充值成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
