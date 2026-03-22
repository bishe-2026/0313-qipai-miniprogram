package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chessroom.dto.UserDTO;
import com.chessroom.entity.MemberLevel;
import com.chessroom.entity.User;
import com.chessroom.mapper.MemberLevelMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MemberLevelMapper memberLevelMapper;

    @Override
    public Page<User> getUserList(Integer page, Integer size, String keyword) {
        Page<User> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(User::getNickname, keyword)
                   .or()
                   .like(User::getPhone, keyword);
        }
        wrapper.orderByDesc(User::getCreatedAt);
        
        Page<User> result = userMapper.selectPage(pageParam, wrapper);
        
        // 填充会员等级信息
        for (User user : result.getRecords()) {
            if (user.getMemberLevelId() != null) {
                MemberLevel level = memberLevelMapper.selectById(user.getMemberLevelId());
                user.setMemberLevel(level);
            }
        }
        
        return result;
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.selectById(id);
        if (user != null && user.getMemberLevelId() != null) {
            MemberLevel level = memberLevelMapper.selectById(user.getMemberLevelId());
            user.setMemberLevel(level);
        }
        return user;
    }

    @Override
    public void updateUser(Long id, UserDTO dto) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        if (dto.getMemberLevelId() != null) {
            user.setMemberLevelId(dto.getMemberLevelId());
        }
        if (dto.getPoints() != null) {
            user.setPoints(dto.getPoints());
        }
        if (dto.getBalance() != null) {
            user.setBalance(dto.getBalance());
        }
        if (dto.getStatus() != null) {
            user.setStatus(dto.getStatus());
        }
        
        userMapper.updateById(user);
    }

    @Override
    public void updateProfile(Long userId, UserDTO dto) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        if (dto.getNickname() != null) {
            user.setNickname(dto.getNickname());
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone());
        }
        if (dto.getAvatar() != null) {
            user.setAvatar(dto.getAvatar());
        }
        if (dto.getGender() != null) {
            user.setGender(dto.getGender());
        }
        
        userMapper.updateById(user);
    }

    @Override
    public void recharge(Long userId, BigDecimal amount) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        
        user.setBalance(user.getBalance().add(amount));
        // 充值赠送积分（1元=1积分）
        user.setPoints(user.getPoints() + amount.intValue());
        
        // 检查是否需要升级会员等级
        checkMemberLevelUpgrade(user);
        
        userMapper.updateById(user);
    }

    private void checkMemberLevelUpgrade(User user) {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.le(MemberLevel::getMinPoints, user.getPoints())
               .orderByDesc(MemberLevel::getMinPoints)
               .last("LIMIT 1");
        
        MemberLevel level = memberLevelMapper.selectOne(wrapper);
        if (level != null && !level.getId().equals(user.getMemberLevelId())) {
            user.setMemberLevelId(level.getId());
        }
    }
}
