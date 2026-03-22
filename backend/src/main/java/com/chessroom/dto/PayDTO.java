package com.chessroom.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PayDTO {
    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod; // wechat, alipay, balance, cash
}
