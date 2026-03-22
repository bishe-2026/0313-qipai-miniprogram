package com.chessroom.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.chessroom.entity.Reservation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ReservationMapper extends BaseMapper<Reservation> {
}
