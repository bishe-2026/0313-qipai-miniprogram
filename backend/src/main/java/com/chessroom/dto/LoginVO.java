package com.chessroom.dto;

import lombok.Data;

@Data
public class LoginVO {
    private Long id;
    private String username;
    private String name;
    private String avatar;
    private String role;
    private String token;
    private String userType;
}
