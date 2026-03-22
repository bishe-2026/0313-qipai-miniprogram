package com.chessroom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class MemberLevelDTO {
    @NotBlank(message = "等级名称不能为空")
    private String name;
    
    private BigDecimal discount;
    
    private Integer minPoints;
    
    private String description;
}
