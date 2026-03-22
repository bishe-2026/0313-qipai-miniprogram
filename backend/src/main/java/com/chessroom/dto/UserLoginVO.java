package com.chessroom.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserLoginVO {
    private Long id;
    private String openid;
    private String nickname;
    private String avatar;
    private Integer gender;
    private String phone;
    private Long memberLevelId;
    private String memberLevelName;
    private BigDecimal discount;
    private Integer points;
    private BigDecimal balance;
    private String token;
}
