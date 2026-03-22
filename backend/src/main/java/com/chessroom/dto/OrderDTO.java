package com.chessroom.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderDTO {
    @NotNull(message = "包间ID不能为空")
    private Long roomId;
    
    private Long reservationId;
    
    private String remark;
}
