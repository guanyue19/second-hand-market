package com.example.market.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProductVO {
    private Long id;
    private Long merchantId;
    private Long categoryId;
    private String name;
    private BigDecimal originalPrice;
    private BigDecimal price;
    private String size;
    private String description;
    private Integer allowBargain;
    private Integer stock;
    private String itemCondition;
    private Integer status;
    private Integer salesCount;
    private String merchantName;
    private Integer merchantLevel;
    private BigDecimal goodRate;
}
