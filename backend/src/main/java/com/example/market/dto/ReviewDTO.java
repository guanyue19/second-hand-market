package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class ReviewDTO {

    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分需在 1-5 之间")
    @Max(value = 5, message = "评分需在 1-5 之间")
    private Integer rating;

    private String content;
}
