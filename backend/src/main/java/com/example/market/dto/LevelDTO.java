package com.example.market.dto;

import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class LevelDTO {

    @NotNull(message = "等级不能为空")
    @Min(value = 1, message = "等级需在 1-5 之间")
    @Max(value = 5, message = "等级需在 1-5 之间")
    private Integer level;
}
