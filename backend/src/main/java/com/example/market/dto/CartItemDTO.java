package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;

@Data
public class CartItemDTO {

    @NotNull(message = "商品不能为空")
    private Long productId;

    @NotNull(message = "数量不能为空")
    private Integer quantity;
}
