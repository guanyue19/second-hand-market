package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class OrderCreateDTO {

    @NotEmpty(message = "购物车条目不能为空")
    private List<Long> cartItemIds;

    private Integer usePoints;
}
