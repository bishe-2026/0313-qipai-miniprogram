package com.chessroom.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("product_stock_log")
public class ProductStockLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long productId;

    private String changeType;

    private Integer changeQuantity;

    private Integer beforeStock;

    private Integer afterStock;

    private String sourceType;

    private Long sourceId;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
