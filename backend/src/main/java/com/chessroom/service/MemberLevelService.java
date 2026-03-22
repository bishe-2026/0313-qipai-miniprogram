package com.chessroom.service;

import com.chessroom.dto.MemberLevelDTO;
import com.chessroom.entity.MemberLevel;

import java.util.List;

public interface MemberLevelService {

    /**
     * 获取所有会员等级
     */
    List<MemberLevel> getAllLevels();

    /**
     * 获取会员等级详情
     */
    MemberLevel getLevelById(Long id);

    /**
     * 创建会员等级
     */
    void createLevel(MemberLevelDTO dto);

    /**
     * 更新会员等级
     */
    void updateLevel(Long id, MemberLevelDTO dto);

    /**
     * 删除会员等级
     */
    void deleteLevel(Long id);
}
