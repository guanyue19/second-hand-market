package com.example.market.vo;

import com.example.market.entity.CartItem;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
public class CartItemVO extends CartItem {
    private String productName;
    private BigDecimal price;
    private Integer stock;
    private String image;
}
