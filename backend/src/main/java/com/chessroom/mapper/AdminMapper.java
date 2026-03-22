package com.chessroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chessroom.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
}
