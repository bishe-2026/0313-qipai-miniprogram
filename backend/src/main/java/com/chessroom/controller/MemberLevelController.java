package com.chessroom.controller;

import com.chessroom.dto.MemberLevelDTO;
import com.chessroom.dto.Result;
import com.chessroom.entity.MemberLevel;
import com.chessroom.service.MemberLevelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/member-levels")
public class MemberLevelController {

    @Autowired
    private MemberLevelService memberLevelService;

    /**
     * 获取所有会员等级
     */
    @GetMapping
    public Result<List<MemberLevel>> getAllLevels() {
        List<MemberLevel> levels = memberLevelService.getAllLevels();
        return Result.success(levels);
    }

    /**
     * 获取会员等级详情
     */
    @GetMapping("/{id}")
    public Result<MemberLevel> getLevelById(@PathVariable Long id) {
        MemberLevel level = memberLevelService.getLevelById(id);
        if (level == null) {
            return Result.error("会员等级不存在");
        }
        return Result.success(level);
    }

    /**
     * 创建会员等级
     */
    @PostMapping
    public Result<Void> createLevel(@Valid @RequestBody MemberLevelDTO dto) {
        try {
            memberLevelService.createLevel(dto);
            return Result.successMessage("创建成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新会员等级
     */
    @PutMapping("/{id}")
    public Result<Void> updateLevel(@PathVariable Long id, @RequestBody MemberLevelDTO dto) {
        try {
            memberLevelService.updateLevel(id, dto);
            return Result.successMessage("更新成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除会员等级
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteLevel(@PathVariable Long id) {
        try {
            memberLevelService.deleteLevel(id);
            return Result.successMessage("删除成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
