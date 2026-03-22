package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chessroom.dto.*;
import com.chessroom.entity.Admin;
import com.chessroom.entity.MemberLevel;
import com.chessroom.entity.User;
import com.chessroom.mapper.AdminMapper;
import com.chessroom.mapper.MemberLevelMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.AuthService;
import com.chessroom.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MemberLevelMapper memberLevelMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    public LoginVO adminLogin(LoginDTO dto) {
        // MD5加密密码
        String password = DigestUtils.md5DigestAsHex(dto.getPassword().getBytes());
        
        // 查询管理员
        LambdaQueryWrapper<Admin> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Admin::getUsername, dto.getUsername())
               .eq(Admin::getPassword, password)
               .eq(Admin::getStatus, 1);
        
        Admin admin = adminMapper.selectOne(wrapper);
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(admin.getId(), "admin");

        // 返回登录信息
        LoginVO vo = new LoginVO();
        vo.setId(admin.getId());
        vo.setUsername(admin.getUsername());
        vo.setName(admin.getName());
        vo.setAvatar(admin.getAvatar());
        vo.setRole(admin.getRole());
        vo.setToken(token);
        vo.setUserType("admin");
        
        return vo;
    }

    @Override
    public UserLoginVO wxLogin(WxLoginDTO dto) {
        // 模拟微信登录：使用code生成模拟的openid
        String openid = "wx_" + (dto.getCode() != null ? dto.getCode() : UUID.randomUUID().toString().replace("-", "").substring(0, 16));
        
        // 查询用户是否存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getOpenid, openid);
        User user = userMapper.selectOne(wrapper);
        
        if (user == null) {
            // 新用户，自动注册
            user = new User();
            user.setOpenid(openid);
            user.setNickname(dto.getNickname() != null ? dto.getNickname() : "微信用户");
            user.setAvatar(dto.getAvatar() != null ? dto.getAvatar() : "");
            user.setGender(dto.getGender() != null ? dto.getGender() : 0);
            user.setMemberLevelId(1737800000000000001L); // 默认普通会员
            user.setPoints(0);
            user.setBalance(BigDecimal.ZERO);
            user.setStatus(1);
            userMapper.insert(user);
        } else {
            // 更新用户信息
            if (dto.getNickname() != null) {
                user.setNickname(dto.getNickname());
            }
            if (dto.getAvatar() != null) {
                user.setAvatar(dto.getAvatar());
            }
            if (dto.getGender() != null) {
                user.setGender(dto.getGender());
            }
            userMapper.updateById(user);
        }

        // 获取会员等级信息
        MemberLevel memberLevel = memberLevelMapper.selectById(user.getMemberLevelId());

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), "user");

        // 返回用户信息
        return buildUserLoginVO(user, memberLevel, token);
    }

    @Override
    public UserLoginVO getCurrentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        MemberLevel memberLevel = memberLevelMapper.selectById(user.getMemberLevelId());
        return buildUserLoginVO(user, memberLevel, null);
    }

    private UserLoginVO buildUserLoginVO(User user, MemberLevel memberLevel, String token) {
        UserLoginVO vo = new UserLoginVO();
        vo.setId(user.getId());
        vo.setOpenid(user.getOpenid());
        vo.setNickname(user.getNickname());
        vo.setAvatar(user.getAvatar());
        vo.setGender(user.getGender());
        vo.setPhone(user.getPhone());
        vo.setMemberLevelId(user.getMemberLevelId());
        vo.setPoints(user.getPoints());
        vo.setBalance(user.getBalance());
        vo.setToken(token);
        
        if (memberLevel != null) {
            vo.setMemberLevelName(memberLevel.getName());
            vo.setDiscount(memberLevel.getDiscount());
        }
        
        return vo;
    }
}
