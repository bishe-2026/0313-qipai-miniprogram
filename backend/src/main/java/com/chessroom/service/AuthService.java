package com.chessroom.service;

import com.chessroom.dto.*;

public interface AuthService {

    /**
     * 管理员登录
     */
    LoginVO adminLogin(LoginDTO dto);

    /**
     * 微信小程序登录（模拟）
     */
    UserLoginVO wxLogin(WxLoginDTO dto);

    /**
     * 获取当前登录用户信息
     */
    UserLoginVO getCurrentUser(Long userId);
}
