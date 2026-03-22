package com.chessroom.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.UserDTO;
import com.chessroom.entity.User;

public interface UserService {

    /**
     * 分页查询用户列表
     */
    Page<User> getUserList(Integer page, Integer size, String keyword);

    /**
     * 获取用户详情
     */
    User getUserById(Long id);

    /**
     * 更新用户信息
     */
    void updateUser(Long id, UserDTO dto);

    /**
     * 更新当前用户信息
     */
    void updateProfile(Long userId, UserDTO dto);

    /**
     * 用户充值
     */
    void recharge(Long userId, java.math.BigDecimal amount);
}
