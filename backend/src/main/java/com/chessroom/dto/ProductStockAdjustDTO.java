package com.chessroom.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ProductStockAdjustDTO {

    @NotNull(message = "库存变动数量不能为空")
    private Integer changeQuantity;

    private String remark;
}
