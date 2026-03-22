package com.chessroom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RoomDTO {
    @NotBlank(message = "包间名称不能为空")
    private String name;
    
    @NotBlank(message = "包间类型不能为空")
    private String type;
    
    @NotNull(message = "小时价格不能为空")
    private BigDecimal hourlyRate;
    
    private Integer capacity;
    
    private String status;
    
    private String image;
    
    private String description;
}
