package com.chessroom.dto;

import lombok.Data;

@Data
public class WxLoginDTO {
    // 模拟微信登录，使用code换取openid
    private String code;
    
    // 用户信息（模拟）
    private String nickname;
    private String avatar;
    private Integer gender;
}
