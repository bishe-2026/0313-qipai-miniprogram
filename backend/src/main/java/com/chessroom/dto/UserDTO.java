package com.chessroom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDTO {
    private String nickname;
    private String phone;
    private String avatar;
    private Integer gender;
    private Long memberLevelId;
    private Integer points;
    private BigDecimal balance;
    private Integer status;
}
