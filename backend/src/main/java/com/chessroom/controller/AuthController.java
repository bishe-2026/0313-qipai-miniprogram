package com.chessroom.controller;

import com.chessroom.dto.*;
import com.chessroom.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 管理员登录
     */
    @PostMapping("/admin-login")
    public Result<LoginVO> adminLogin(@Valid @RequestBody LoginDTO dto) {
        try {
            LoginVO vo = authService.adminLogin(dto);
            return Result.success("登录成功", vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 微信小程序登录（模拟）
     */
    @PostMapping("/wx-login")
    public Result<UserLoginVO> wxLogin(@RequestBody WxLoginDTO dto) {
        try {
            UserLoginVO vo = authService.wxLogin(dto);
            return Result.success("登录成功", vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/current")
    public Result<UserLoginVO> getCurrentUser(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            UserLoginVO vo = authService.getCurrentUser(userId);
            return Result.success(vo);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
