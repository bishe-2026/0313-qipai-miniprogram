package com.chessroom.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chessroom.dto.MemberLevelDTO;
import com.chessroom.entity.MemberLevel;
import com.chessroom.entity.User;
import com.chessroom.mapper.MemberLevelMapper;
import com.chessroom.mapper.UserMapper;
import com.chessroom.service.MemberLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MemberLevelServiceImpl implements MemberLevelService {

    @Autowired
    private MemberLevelMapper memberLevelMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<MemberLevel> getAllLevels() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(MemberLevel::getMinPoints);
        return memberLevelMapper.selectList(wrapper);
    }

    @Override
    public MemberLevel getLevelById(Long id) {
        return memberLevelMapper.selectById(id);
    }

    @Override
    public void createLevel(MemberLevelDTO dto) {
        MemberLevel level = new MemberLevel();
        level.setName(dto.getName());
        level.setDiscount(dto.getDiscount() != null ? dto.getDiscount() : BigDecimal.ONE);
        level.setMinPoints(dto.getMinPoints() != null ? dto.getMinPoints() : 0);
        level.setDescription(dto.getDescription());
        memberLevelMapper.insert(level);
    }

    @Override
    public void updateLevel(Long id, MemberLevelDTO dto) {
        MemberLevel level = memberLevelMapper.selectById(id);
        if (level == null) {
            throw new RuntimeException("会员等级不存在");
        }
        
        if (dto.getName() != null) {
            level.setName(dto.getName());
        }
        if (dto.getDiscount() != null) {
            level.setDiscount(dto.getDiscount());
        }
        if (dto.getMinPoints() != null) {
            level.setMinPoints(dto.getMinPoints());
        }
        if (dto.getDescription() != null) {
            level.setDescription(dto.getDescription());
        }
        
        memberLevelMapper.updateById(level);
    }

    @Override
    public void deleteLevel(Long id) {
        // 检查是否有用户使用该等级
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getMemberLevelId, id);
        Long count = userMapper.selectCount(wrapper);
        
        if (count > 0) {
            throw new RuntimeException("该会员等级下还有用户，无法删除");
        }
        
        memberLevelMapper.deleteById(id);
    }
}
