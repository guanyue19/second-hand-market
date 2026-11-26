package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductDTO {

    @NotBlank(message = "商品名称不能为空")
    private String name;

    @NotNull(message = "分类不能为空")
    private Long categoryId;

    private BigDecimal originalPrice;

    @NotNull(message = "价格不能为空")
    private BigDecimal price;

    private String size;
    private String description;
    private Integer allowBargain;

    @NotNull(message = "库存数量不能为空")
    private Integer stock;

    private String itemCondition;
    private List<String> images;
}
