package com.example.market.vo;

import com.example.market.entity.Order;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class OrderVO extends Order {
    private String productName;
    private String merchantName;
    private String productImage;
}
