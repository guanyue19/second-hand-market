package com.example.market.vo;

import com.example.market.entity.Product;
import com.example.market.entity.ProductReview;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductDetailVO extends Product {
    private String merchantName;
    private Integer merchantLevel;
    private BigDecimal goodRate;
    private List<String> images;
    private List<ProductReview> reviews;
}
